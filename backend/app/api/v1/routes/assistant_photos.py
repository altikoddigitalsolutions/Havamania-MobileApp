"""Owner-derived, no-store proxy for bridge v5 photo history reads."""
from threading import BoundedSemaphore

from fastapi import APIRouter, Depends
from fastapi.responses import JSONResponse, Response
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.api.v1.routes.chatbot import _deletion_pending
from app.db.session import get_db
from app.dependencies.auth import get_current_user
from app.models.user import User
from app.services.assistant_consent import consent_state
from app.services.assistant_photo_read import (
    PhotoListRequest,
    PhotoReadRequest,
    assistant_photo_read_client,
)
from app.services.chatbot_bridge import BridgeError

router = APIRouter()
_slots = BoundedSemaphore(4)
_HEADERS = {"Cache-Control": "private, no-store", "X-Content-Type-Options": "nosniff"}


def _check(db, owner):
    if db.scalar(select(User.id).where(User.id == owner)) is None or _deletion_pending(db, owner):
        raise BridgeError(409, "account_deletion_pending", "Hesap silinirken fotoğraflar açılamaz.")
    # Preserve the application's existing withdrawal behavior; no new consent version is requested for reads.
    consent = consent_state(db, owner)
    if consent is None or not consent.assistant_accepted:
        raise BridgeError(403, "photo_access_blocked", "Fotoğrafları açmak için asistan izinlerini kontrol edin.")


def _run(payload, user, db, listing):
    owner = user.id
    acquired = False
    try:
        _check(db, owner)
        acquired = _slots.acquire(blocking=False)
        if not acquired:
            raise BridgeError(503, "busy", "Fotoğraf hizmeti yoğun. Biraz sonra tekrar deneyin.", "5")
        if listing:
            result = assistant_photo_read_client.list_photos(owner, payload.conversation_id)
        else:
            result = assistant_photo_read_client.read_photo(owner, payload.attachment_id, payload.variant)
        db.expire_all()
        _check(db, owner)
        if listing:
            return JSONResponse(result.model_dump(mode="json"), headers=_HEADERS)
        return Response(result[0], media_type=result[1], headers=_HEADERS)
    except BridgeError as error:
        headers = dict(_HEADERS)
        if error.retry_after:
            headers["Retry-After"] = error.retry_after
        return JSONResponse(status_code=error.status, content={"error": error.code, "message": error.message}, headers=headers)
    finally:
        if acquired:
            _slots.release()


@router.post("/photo")
def read_photo(payload: PhotoReadRequest, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    return _run(payload, user, db, False)


@router.post("/photos")
def list_photos(payload: PhotoListRequest, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    return _run(payload, user, db, True)
