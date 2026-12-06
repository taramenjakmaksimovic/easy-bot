package com.example.easybot.ui.chat

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.easybot.viewmodel.ChatViewModel
import java.util.Locale


@Composable
fun ChatPage(
    modifier: Modifier=Modifier,
    viewModel: ChatViewModel,
    onExitApp: (() -> Unit)? = null
){
    val context = LocalContext.current
    Column(
        modifier = modifier.background(Color.White)
    ) {
        AppHeader()
        MessageList(
            modifier = Modifier.weight(1f),
            messageList = viewModel.messageList
        )
        MessageInput(
            onMessageSend = { input ->
                val command = input.trim().lowercase(Locale.ROOT)
                if (command in setOf("exit", "quit", "q", "bye")) {
                    onExitApp?.invoke() ?: (context as? Activity)?.finish()
                } else {
                    viewModel.sendMessage(input)
                }
            },
            isSending = viewModel.isSending
        )
    }
}