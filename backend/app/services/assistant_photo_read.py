"""Authenticated bridge reads; bounded RAM only, no disk or signed URL forwarding."""
import json
from datetime import datetime
from typing import Literal
from uuid import UUID

import httpx
from pydantic import BaseModel, ConfigDict, Field, ValidationError

from app.core.config import get_settings
from app.services.chatbot_bridge import BridgeError

MAX_IMAGE_BYTES = 20 * 1024 * 1024
MAX_LIST_BYTES = 2 * 1024 * 1024
MEDIA = {"image/jpeg", "image/png", "image/webp", "image/gif"}


class PhotoReadRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    attachment_id: UUID
    variant: Literal["preview", "full"] = "preview"


class PhotoListRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    conversation_id: UUID


class ConversationPhoto(BaseModel):
    attachment_id: UUID
    message_id: UUID | None
    media_type: Literal["image/jpeg", "image/png", "image/webp", "image/gif"]
    size: int = Field(gt=0, le=MAX_IMAGE_BYTES, strict=True)
    created_at: datetime


class ConversationPhotos(BaseModel):
    conversation_id: UUID
    photos: list[ConversationPhoto] = Field(max_length=10000)


def _invalid():
    return BridgeError(502, "invalid_response", "Fotoğraf hizmetinden geçerli yanıt alınamadı.")


def _error(status, content, headers):
    try:
        body = json.loads(content)
        code = body.get("error") if isinstance(body, dict) else None
    except (ValueError, UnicodeError):
        code = None
    retry = headers.get("retry-after", "5")
    retry = retry if retry.isascii() and retry.isdigit() and len(retry) <= 5 and 1 <= int(retry) <= 86400 else "5"
    if status == 404 and code == "not_found":
        return BridgeError(404, "not_found", "Fotoğraf artık kullanılamıyor.")
    if status in {401, 403}:
        return BridgeError(503, "bridge_auth_failed", "Fotoğraf hizmetinin bağlantı ayarları doğrulanamadı.")
    if status in {404, 405, 501}:
        return BridgeError(503, "photo_endpoint_unavailable", "Fotoğraf görüntüleme hizmeti henüz hazır değil.")
    if status == 429:
        return BridgeError(429, "rate_limited", "Fotoğrafları çok hızlı açıyorsunuz. Biraz sonra tekrar deneyin.", retry)
    if status == 503 and code == "busy":
        return BridgeError(503, "busy", "Fotoğraf hizmeti yoğun. Biraz sonra tekrar deneyin.", retry)
    if status == 503 and code == "not_configured":
        return BridgeError(503, "not_configured", "Fotoğraf hizmeti henüz hazır değil.")
    if status == 400:
        return BridgeError(400, "invalid_request", "Fotoğraf isteği geçerli değil.")
    if status == 504:
        return BridgeError(504, "timeout", "Fotoğraf zamanında alınamadı.")
    return BridgeError(503, "unavailable", "Fotoğraf şu anda alınamıyor. Daha sonra tekrar deneyin.")


def image_matches(content: bytes, media: str):
    return bool(content) and {
        "image/jpeg": content.startswith(b"\xff\xd8\xff"),
        "image/png": content.startswith(b"\x89PNG\r\n\x1a\n"),
        "image/webp": len(content) >= 12 and content[:4] == b"RIFF" and content[8:12] == b"WEBP",
        "image/gif": content[:6] in {b"GIF87a", b"GIF89a"},
    }.get(media, False)


class AssistantPhotoReadClient:
    def __init__(self, base_url=None, api_key=None, transport=None):
        settings = get_settings()
        self.base_url = (base_url or settings.chatbot_base_url).rstrip("/")
        self._key = api_key if api_key is not None else (settings.chatbot_api_key.get_secret_value() if settings.chatbot_api_key else "")
        self._transport = transport

    def _read(self, path, payload, limit):
        if not self._key:
            raise BridgeError(503, "not_configured", "Fotoğraf hizmeti henüz hazır değil.")
        try:
            with (
                httpx.Client(timeout=httpx.Timeout(20, connect=5), follow_redirects=False,
                             transport=self._transport) as client,
                client.stream("POST", f"{self.base_url}/{path}", json=payload,
                              headers={"Authorization": f"Bearer {self._key}"}) as response,
            ):
                cap = limit if response.status_code == 200 else 8192
                body = bytearray()
                for chunk in response.iter_bytes():
                    if len(body) + len(chunk) > cap:
                        raise _invalid()
                    body.extend(chunk)
                if response.status_code != 200:
                    raise _error(response.status_code, body, response.headers)
                return bytes(body), response.headers.get("content-type", "").split(";")[0].strip().lower()
        except httpx.TimeoutException:
            raise BridgeError(504, "timeout", "Fotoğraf zamanında alınamadı.") from None
        except httpx.RequestError:
            raise BridgeError(503, "unavailable", "Fotoğraf şu anda alınamıyor. Daha sonra tekrar deneyin.") from None

    def read_photo(self, user_id, attachment_id, variant):
        content, media = self._read("photo", {"user_id": user_id, "attachment_id": str(attachment_id), "variant": variant}, MAX_IMAGE_BYTES)
        if media not in MEDIA or (variant == "preview" and media != "image/webp") or not image_matches(content, media):
            raise _invalid()
        return content, media

    def list_photos(self, user_id, conversation_id):
        content, media = self._read("photos", {"user_id": user_id, "conversation_id": str(conversation_id)}, MAX_LIST_BYTES)
        if media != "application/json":
            raise _invalid()
        try:
            result = ConversationPhotos.model_validate_json(content)
        except (ValueError, ValidationError):
            raise _invalid() from None
        if str(result.conversation_id) != str(conversation_id):
            raise _invalid()
        return result


assistant_photo_read_client = AssistantPhotoReadClient()
