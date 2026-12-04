package com.havamania

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.havamania.ui.theme.*

/** Real screen/models in a separate QA package with fake demo configuration; absent from release. */
open class AssistantRecreationTestActivity : ComponentActivity() {
    lateinit var model: AiChatViewModel
        private set
    var route by mutableStateOf<String?>(null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        check(packageName == "com.havamania.qa.lifecycle")
        FirebaseApp.initializeApp(this)
        check(FirebaseApp.getInstance().options.projectId == "demo-havamania-audit")
        check(FirebaseAuth.getInstance().currentUser == null)
        route = savedInstanceState?.getString("fixture-route")
        val provider = ViewModelProvider(this)
        model = provider[AiChatViewModel::class.java]
        val history = provider[AiHistoryViewModel::class.java]
        setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                ProvideResponsiveLayout {
                    MaterialTheme(colorScheme = ThemeManager.getColorScheme(AppTheme.DARK)) {
                        AiChatScreen(conversationId = route, onBack = {}, onStartNewChat = { route = null },
                            onNavigateToTravelCreate = { _, _ -> }, viewModel = model,
                            historyViewModel = history)
                    }
                }
            }
        }
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("fixture-route", route)
        super.onSaveInstanceState(outState)
    }
}
