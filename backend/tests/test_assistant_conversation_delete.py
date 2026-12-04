import json
from datetime import UTC
from uuid import uuid4

import httpx
import pytest
from app.api.v1.routes import assistant_photos as route
from app.models.chatbot_request import ChatbotRequest
from app.models.user import User
from app.services.assistant_conversation_delete import (
    AssistantConversationDeleteClient,
    ConversationDeleteReceipt,
)
from app.services.chatbot_bridge import BridgeError
from app.services.chatbot_usage import chatbot_usage_service
from sqlalchemy import select

from test_assistant_consent import signup


@pytest.mark.parametrize("deleted,photos", [(1, 2), (0, 0)])
def test_owner_contract_and_idempotent_receipt(deleted, photos):
    conversation = uuid4()
    def handle(request):
        assert request.url.path == "/bridge/delete-conversation"
        assert request.headers["Authorization"] == "Bearer fake-key"
        assert json.loads(request.content) == {"user_id": "owner", "conversation_id": str(conversation)}
        return httpx.Response(200, json={"deleted_conversations": deleted, "deleted_photos": photos})
    bridge = AssistantConversationDeleteClient("https://example.test/bridge", "fake-key", httpx.MockTransport(handle))
    assert bridge.delete("owner", conversation).deleted_photos == photos


@pytest.mark.parametrize("body", [{}, {"deleted_conversations": True, "deleted_photos": 0},
    {"deleted_conversations": 2, "deleted_photos": 0}, {"deleted_conversations": 0, "deleted_photos": 1},
    {"deleted_conversations": 1, "deleted_photos": -1}])
def test_malformed_receipt_never_acknowledges(body):
    bridge = AssistantConversationDeleteClient("https://example.test", "fake-key",
        httpx.MockTransport(lambda r: httpx.Response(200, json=body)))
    with pytest.raises(BridgeError) as error:
        bridge.delete("owner", uuid4())
    assert error.value.code == "deletion_pending"


@pytest.mark.parametrize("status,code", [(401, "bridge_auth_failed"), (404, "deletion_endpoint_unavailable"),
    (302, "deletion_pending"), (500, "deletion_pending"), (429, "rate_limited")])
def test_failure_is_not_success_or_a_firebase_logout(status, code):
    calls = []
    def handle(request):
        calls.append(request)
        return httpx.Response(status, json={"secret": "must-not-leak"}, headers={"Retry-After": "7"})
    bridge = AssistantConversationDeleteClient("https://example.test", "fake-key", httpx.MockTransport(handle))
    with pytest.raises(BridgeError) as error:
        bridge.delete("owner", uuid4())
    assert error.value.code == code and "must-not-leak" not in str(error.value)
    assert len(calls) == 1


def test_timeout_never_retries_automatically():
    calls = []
    def handle(request):
        calls.append(request)
        raise httpx.ReadTimeout("sensitive request details", request=request)
    bridge = AssistantConversationDeleteClient("https://example.test", "fake-key", httpx.MockTransport(handle))
    with pytest.raises(BridgeError) as error:
        bridge.delete("owner", uuid4())
    assert len(calls) == 1 and "sensitive" not in str(error.value)


def test_route_derives_owner_without_consent_and_purges_only_matching_replays(client, db_session, monkeypatch):
    conversation = str(uuid4())
    payload = {"conversation_id": conversation}
    assert client.post("/v1/chatbot/delete-conversation", json=payload).status_code == 401
    headers = signup(client, "delete-owner@example.com")
    signup(client, "delete-other@example.com")
    owner = db_session.scalar(select(User.id).where(User.email == "delete-owner@example.com"))
    other = db_session.scalar(select(User.id).where(User.email == "delete-other@example.com"))
    def cached(uid, cid):
        record = chatbot_usage_service.reserve_request(db_session, uid, 10, str(uuid4()))
        row = db_session.get(ChatbotRequest, record)
        row.platform_payload = {"conversation_id": cid, "question": "private"}
        row.cached_reply = {"conversation_id": cid, "answer": "private"}
        row.status = "complete"
        row.replay_until = 9999999999
        db_session.commit()
        return record
    target, unrelated, foreign = cached(owner, conversation), cached(owner, str(uuid4())), cached(other, conversation)
    calls = []
    class Bridge:
        def delete(self, uid, cid):
            calls.append((uid, str(cid)))
            return ConversationDeleteReceipt(deleted_conversations=0, deleted_photos=0)
    monkeypatch.setattr(route, "assistant_conversation_delete_client", Bridge())
    response = client.post("/v1/chatbot/delete-conversation", headers=headers, json=payload)
    assert response.status_code == 200 and "no-store" in response.headers["cache-control"]
    assert calls == [(owner, conversation)]
    db_session.expire_all()
    assert db_session.get(ChatbotRequest, target).cached_reply is None
    assert db_session.get(ChatbotRequest, target).platform_payload is None
    assert db_session.get(ChatbotRequest, unrelated).cached_reply is not None
    assert db_session.get(ChatbotRequest, foreign).cached_reply is not None
    assert client.post("/v1/chatbot/delete-conversation", headers=headers,
        json={**payload, "user_id": other}).status_code == 422


def test_deletion_between_reservation_and_model_call_cannot_resend_old_body(client, db_session, assistant_texts, monkeypatch):
    from app.api.v1.routes import chatbot
    from app.models.chatbot_usage_daily import ChatbotUsageDaily
    from app.schemas.chatbot import PlatformChatbotReply

    from test_assistant_consent import accept
    headers = signup(client, "deletion-race@example.com")
    assert accept(client, headers).status_code == 200
    conversation = str(uuid4())
    calls = []
    class Bridge:
        def ask(self, **payload):
            calls.append(payload)
            return PlatformChatbotReply(answer="Should not happen", conversation_id=conversation, message_id=uuid4())
    def delete_between_steps(db, owner, lock=False):
        if lock:
            rows = db.scalars(select(ChatbotRequest).where(ChatbotRequest.user_id == owner)).all()
            for row in rows:
                row.platform_payload = None
                row.cached_reply = None
                row.replay_until = 0
            db.commit()
        return False
    monkeypatch.setattr(chatbot, "chatbot_bridge_client", Bridge())
    monkeypatch.setattr(chatbot, "_deletion_pending", delete_between_steps)
    response = client.post("/v1/chatbot/ask", headers=headers,
        json={"question": "Seyahatimi yorumla", "conversation_id": conversation, "request_id": str(uuid4()), "consent_version": 2})
    assert response.status_code == 409 and response.json()["error"] == "request_expired"
    assert calls == []
    usage = db_session.scalar(select(ChatbotUsageDaily))
    assert usage.message_count == 0


@pytest.mark.parametrize("status", [429, 503])
def test_server_pause_reaches_mobile_route(client, monkeypatch, status):
    headers = signup(client, f"pause-{status}@example.com")
    calls = []
    def handle(request):
        calls.append(request)
        return httpx.Response(status, headers={"Retry-After": "120"}, json={"private": "hidden"})
    bridge = AssistantConversationDeleteClient("https://example.test", "fake-key", httpx.MockTransport(handle))
    monkeypatch.setattr(route, "assistant_conversation_delete_client", bridge)
    response = client.post("/v1/chatbot/delete-conversation", headers=headers,
                           json={"conversation_id": str(uuid4())})
    assert response.status_code == status
    assert response.headers["Retry-After"] == "120"
    assert "hidden" not in response.text
    assert len(calls) == 1


@pytest.mark.parametrize("raw,expected", [(None, "5"), ("invalid", "5"), ("0", "1"),
    ("-1", "5"), ("99999999999999999999999", "86400"), ("7", "7"),
    ("Thu, 01 Jan 1970 00:01:00 GMT", "60"), ("Wed, 31 Dec 1969 23:59:59 GMT", "1")])
def test_pause_header_sanitization(raw, expected):
    from datetime import datetime

    from app.services.assistant_conversation_delete import deletion_retry_after
    assert deletion_retry_after(raw, datetime(1970, 1, 1, tzinfo=UTC)) == expected


@pytest.mark.parametrize("status", [429, 503])
def test_large_error_body_cannot_discard_server_pause(status):
    bridge = AssistantConversationDeleteClient("https://example.test", "fake-key",
        httpx.MockTransport(lambda r: httpx.Response(status, content=b"x" * 5000,
                                                   headers={"Retry-After": "60"})))
    with pytest.raises(BridgeError) as error:
        bridge.delete("owner", uuid4())
    assert error.value.status == status
    assert error.value.retry_after == "60"
