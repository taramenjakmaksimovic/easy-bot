package com.example.easybot.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.easybot.viewmodel.ChatViewModel


@Composable
fun ChatPage(modifier: Modifier=Modifier, viewModel: ChatViewModel){
    Column(
        modifier = modifier.background(Color.White)
    ) {
        AppHeader()
        MessageList(modifier=Modifier.weight(1f), messageList = viewModel.messageList)
        MessageInput(
            onMessageSend = {
                viewModel.sendMessage(it) },
            isSending = viewModel.isSending
        )
    }
}