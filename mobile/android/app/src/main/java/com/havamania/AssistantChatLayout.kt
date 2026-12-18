package com.havamania

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.havamania.ui.theme.HavamaniaScreen

/** Reserve the keyboard outside the Scaffold; its bottom bar measures only the composer. */
@Composable
internal fun AssistantChatScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable BoxScope.(PaddingValues) -> Unit
) {
    HavamaniaScreen(modifier = modifier.imePadding(), topBar = topBar, bottomBar = bottomBar, content = content)
}

/** The jump control has its own row so it cannot cover a message or a photo. */
@Composable
internal fun AssistantConversationPane(
    listState: LazyListState, lastIndex: Int, modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit
) {
    Column(modifier.fillMaxSize()) {
        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth().testTag("assistant-message-list"),
            contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
        JumpToLatestAssistantMessage(listState, lastIndex,
            Modifier.align(Alignment.End).padding(horizontal = 16.dp, vertical = 4.dp))
    }
}
