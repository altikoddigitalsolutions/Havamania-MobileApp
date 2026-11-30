package com.havamania

import androidx.compose.runtime.*
import com.havamania.ui.theme.HavamaniaDialog

@Composable
internal fun ProfileLoadErrorDialog(message: String?, owner: String?, onRetry: () -> Unit, onDismiss: () -> Unit = {}) {
    if (message == null || owner == null) return
    val errorScope = remember(message) { profileLoadErrorScope(message) }
    var dismissed by rememberOwnerFlag(owner, errorScope)
    if (dismissed) return
    HavamaniaDialog(onDismissRequest = { dismissed = true; onDismiss() }, title = "Profil yüklenemedi",
        text = message, confirmText = "Tekrar dene", onConfirm = onRetry, dismissText = "Vazgeç")
}
