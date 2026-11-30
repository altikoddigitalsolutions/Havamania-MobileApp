from uuid import uuid4

import httpx
import pytest
from app.services.assistant_photo_read import AssistantPhotoReadClient
from app.services.chatbot_bridge import BridgeError


@pytest.mark.parametrize("status,body,expected", [
    (404, {"error": "not_found"}, (404, "not_found")),
    (404, {"detail": "Not Found"}, (503, "photo_endpoint_unavailable")),
    (401, {}, (503, "bridge_auth_failed")),
    (503, {"error": "busy"}, (503, "busy")),
])
def test_safe_errors(status, body, expected):
    transport = httpx.MockTransport(lambda r: httpx.Response(status, json=body))
    reader = AssistantPhotoReadClient("https://example.test/bridge", "test-key", transport)
    with pytest.raises(BridgeError) as err:
        reader.read_photo("owner", uuid4(), "full")
    assert (err.value.status, err.value.code) == expected

def test_binary_and_owner_contract():
    import json
    def handle(request):
        assert json.loads(request.content)["user_id"] == "owner"
        assert request.headers["Authorization"] == "Bearer test-key"
        return httpx.Response(200, content=b"RIFF0000WEBPphoto", headers={"content-type": "image/webp"})
    reader = AssistantPhotoReadClient("https://example.test/bridge", "test-key", httpx.MockTransport(handle))
    assert reader.read_photo("owner", uuid4(), "preview")[1] == "image/webp"

def test_foreign_identity_rejected():
    from app.services.assistant_photo_read import PhotoReadRequest
    from pydantic import ValidationError
    with pytest.raises(ValidationError):
        PhotoReadRequest(attachment_id=uuid4(), user_id="foreign")


def test_route_auth_consent_owner_and_no_store(client, db_session, assistant_texts, monkeypatch):
    from app.api.v1.routes import assistant_photos as route
    from app.models.user import User
    from sqlalchemy import select

    from test_assistant_consent import accept, signup
    attachment = str(uuid4())
    payload = {"attachment_id": attachment}
    assert client.post("/v1/chatbot/photo", json=payload).status_code == 401
    headers = signup(client, "history-photo@example.com")
    assert client.post("/v1/chatbot/photo", headers=headers, json=payload).status_code == 403
    assert accept(client, headers).status_code == 200
    owner = db_session.scalar(select(User.id).where(User.email == "history-photo@example.com"))
    calls = []
    class Reader:
        def read_photo(self, uid, aid, variant):
            calls.append((uid, str(aid), variant))
            return b"RIFF0000WEBPphoto", "image/webp"
    monkeypatch.setattr(route, "assistant_photo_read_client", Reader())
    response = client.post("/v1/chatbot/photo", headers=headers, json=payload)
    assert response.status_code == 200
    assert "no-store" in response.headers["cache-control"]
    assert response.headers["x-content-type-options"] == "nosniff"
    assert calls == [(owner, attachment, "preview")]
    assert client.post("/v1/chatbot/photo", headers=headers, json={**payload, "user_id": "foreign"}).status_code == 422


def test_consent_withdrawal_during_read_blocks_response(client, db_session, assistant_texts, monkeypatch):
    from app.api.v1.routes import assistant_photos as route
    from app.models.assistant_consent import AssistantConsent

    from test_assistant_consent import accept, signup
    headers = signup(client, "photo-withdraw@example.com")
    assert accept(client, headers).status_code == 200
    class Reader:
        def read_photo(self, uid, aid, variant):
            consent = db_session.get(AssistantConsent, uid)
            consent.assistant_accepted = False
            db_session.commit()
            return b"RIFF0000WEBPphoto", "image/webp"
    monkeypatch.setattr(route, "assistant_photo_read_client", Reader())
    response = client.post("/v1/chatbot/photo", headers=headers, json={"attachment_id": str(uuid4())})
    assert response.status_code == 403
    assert response.json()["error"] == "photo_access_blocked"
