"""Bounded, idempotent platform conversation deletion; no automatic retries."""
import json
import math
from datetime import datetime, timezone
from email.utils import parsedate_to_datetime
from uuid import UUID

import httpx
from pydantic import BaseModel, ConfigDict, Field, ValidationError, model_validator

from app.core.config import get_settings
from app.services.chatbot_bridge import BridgeError


def deletion_retry_after(raw: str | None, now: datetime | None = None) -> str:
    """Convert server delay to bounded seconds without forwarding untrusted text."""
    value = (raw or "").strip()
    if len(value) > 128:
        return "86400"
    if value.isascii() and value.isdigit():
        return str(min(86400, max(1, int(value))))
    try:
        deadline = parsedate_to_datetime(value)
        if deadline.tzinfo is None:
            return "5"
        seconds = math.ceil((deadline - (now or datetime.now(timezone.utc))).total_seconds())
        return str(min(86400, max(1, seconds)))
    except (TypeError, ValueError, OverflowError):
        return "5"


class ConversationDeleteRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    conversation_id: UUID


class ConversationDeleteReceipt(BaseModel):
    deleted_conversations: int = Field(ge=0, le=1, strict=True)
    deleted_photos: int = Field(ge=0, le=2147483647, strict=True)

    @model_validator(mode="after")
    def consistent(self):
        if self.deleted_conversations == 0 and self.deleted_photos != 0:
            raise ValueError("Inconsistent deletion receipt")
        return self


class AssistantConversationDeleteClient:
    def __init__(self, base_url=None, api_key=None, transport=None):
        settings = get_settings()
        self.base_url = (base_url or settings.chatbot_base_url).rstrip("/")
        self._key = api_key if api_key is not None else (
            settings.chatbot_api_key.get_secret_value() if settings.chatbot_api_key else "")
        self._transport = transport

    def delete(self, owner, conversation):
        if not self._key:
            raise BridgeError(503, "not_configured", "Sohbet silme hizmeti henüz hazır değil.")
        try:
            with (
                httpx.Client(timeout=httpx.Timeout(15, connect=3), follow_redirects=False,
                             transport=self._transport) as client,
                client.stream("POST", f"{self.base_url}/delete-conversation",
                              json={"user_id": owner, "conversation_id": str(conversation)},
                              headers={"Authorization": f"Bearer {self._key}"}) as response,
            ):
                if response.status_code in {401, 403}:
                    raise BridgeError(503, "bridge_auth_failed", "Sohbet silme hizmetinin bağlantı ayarları doğrulanamadı.")
                if response.status_code in {404, 405, 501}:
                    raise BridgeError(503, "deletion_endpoint_unavailable", "Sohbet silme hizmeti sunucuda henüz hazır değil.")
                if response.status_code == 429 or (
                    response.status_code == 503 and "retry-after" in response.headers
                ):
                    retry = deletion_retry_after(response.headers.get("retry-after"))
                    code = "rate_limited" if response.status_code == 429 else "deletion_pending"
                    raise BridgeError(response.status_code, code,
                                      "Biraz bekleyip silme işlemini tekrar deneyin.", retry)
                if response.status_code != 200:
                    raise ValueError("Deletion not acknowledged")
                if response.headers.get("content-type", "").split(";")[0].strip().lower() != "application/json":
                    raise ValueError("Invalid deletion receipt type")
                body = bytearray()
                for chunk in response.iter_bytes():
                    if len(body) + len(chunk) > 4096:
                        raise ValueError("Oversized deletion receipt")
                    body.extend(chunk)
                return ConversationDeleteReceipt.model_validate(json.loads(body))
        except (httpx.RequestError, ValueError, ValidationError):
            raise BridgeError(503, "deletion_pending", "Sohbetin silinmesi doğrulanamadı. Yeniden deneyebilirsiniz.") from None


assistant_conversation_delete_client = AssistantConversationDeleteClient()
