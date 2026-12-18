package com.havamania

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.havamania.ui.theme.*
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TravelDepartureTimeDialog(plan: TravelPlan, busy: Boolean, error: String?,
    onDismiss: () -> Unit, onSave: (String?, String?, LocalDate) -> Unit) {
    val initialTime by rememberSaveable(plan.id) { mutableStateOf(plan.departureTime) }
    val initialDate by rememberSaveable(plan.id) { mutableStateOf(plan.startDate.toString()) }
    val parsed = parseDepartureTime(initialTime)
    val state = rememberTimePickerState(initialHour = parsed?.hour ?: 12, initialMinute = parsed?.minute ?: 0, is24Hour = true)
    val time = String.format(Locale.ROOT, "%02d:%02d", state.hour, state.minute)
    val expectedDate = LocalDate.parse(initialDate)
    val validation = runCatching { changedDepartureTime(plan, initialTime, expectedDate, time) }.exceptionOrNull()?.message
    HavamaniaDialog(title = "Yola çıkış saati", text = "${plan.displayName} · ${expectedDate.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR")))}",
        confirmText = "Kaydet", dismissText = "Vazgeç", confirmEnabled = !busy && validation == null,
        dismissEnabled = !busy, onDismissRequest = { if (!busy) onDismiss() },
        onConfirm = { if (!busy) onSave(time, initialTime, expectedDate) }, scrollableContent = true) {
        // The picker owns only hour/minute; no location, notes or forecast payload is copied into UI state.
        if (!busy) TimeInput(state = state, modifier = Modifier.testTag("trip-time-input"))
        else CircularProgressIndicator()
        Spacer(Modifier.height(8.dp))
        Text("Saat, seyahatin kayıtlı çıkış tarihi için geçerlidir. Güzergâh saatleri yeni seçimine göre hesaplanır.",
            style = HavamaniaTheme.typography.bodySmall)
        (error ?: validation)?.let { Text(it, color = HavamaniaTheme.colors.error) }
        if (initialTime != null) TextButton(enabled = !busy,
            onClick = { onSave(null, initialTime, expectedDate) }) { Text("Saati kaldır") }
    }
}

/** A late database result belongs only to the editor instance that submitted it. */
@Composable
internal fun TravelDepartureTimeEditor(plan: TravelPlan, onDismiss: () -> Unit,
    onSave: (String?, String?, LocalDate, (String?) -> Unit) -> Unit) {
    key(plan.userId, plan.id) {
        var active by remember { mutableStateOf(true) }
        var saving by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        val dismiss by rememberUpdatedState(onDismiss)
        DisposableEffect(Unit) { onDispose { active = false } }
        TravelDepartureTimeDialog(plan, saving, error,
            onDismiss = { if (!saving) dismiss() },
            onSave = { time, expected, date ->
                saving = true; error = null
                onSave(time, expected, date) { failure ->
                    if (active) {
                        saving = false
                        if (failure == null) dismiss() else error = failure
                    }
                }
            })
    }
}
