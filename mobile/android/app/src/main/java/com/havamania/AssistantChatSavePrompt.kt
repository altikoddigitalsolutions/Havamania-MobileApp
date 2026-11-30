package com.havamania

import androidx.compose.runtime.Composable
import com.havamania.ui.theme.HavamaniaDialog

@Composable
internal fun AssistantChatSavePrompt(requested: Boolean, state: ProfileSaveState,
    isSending: Boolean, hasMessages: Boolean, historyUnavailable: Boolean,
    onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val saving = state == ProfileSaveState.Saving
    if (!saving && (!requested || !hasMessages || historyUnavailable)) return
    HavamaniaDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = "Sohbeti kaydet?",
        text = when (state) {
            ProfileSaveState.Saving -> "Kayıt onayı bekleniyor…"
            is ProfileSaveState.Failed -> state.message
            else -> if (isSending) "Yanıt tamamlandığında sohbeti kaydedebilirsin."
                else "Bu sohbeti geçmişe kaydedip yeni bir sohbet başlatmak istiyor musun?"
        },
        confirmText = if (state is ProfileSaveState.Failed) "Tekrar dene" else "Kaydet ve bitir",
        confirmEnabled = !saving && !isSending && hasMessages && !historyUnavailable,
        dismissText = "Vazgeç", dismissEnabled = !saving,
        onConfirm = onConfirm
    )
}
