package com.example.easybot.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easybot.ui.theme.ColorModelMessage
import com.example.easybot.ui.theme.ColorUserMessage
import com.example.easybot.ui.theme.InputContainerColor

@Composable
fun MessageInput(
    onMessageSend: (String) -> Unit,
    isSending: Boolean
) {
    var message by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    Column {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                enabled = !isSending,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                value = message,
                onValueChange = {
                    message = it
                    showError = false
                },
                placeholder = {
                    Text("Type a message...", color = Color.Gray, fontSize = 15.sp)
                },
                isError = showError,
                textStyle = TextStyle(color = ColorModelMessage, fontSize = 15.sp),
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorModelMessage,
                    unfocusedBorderColor = Color.LightGray,
                    cursorColor = ColorUserMessage,
                    focusedContainerColor = InputContainerColor,
                    unfocusedContainerColor = InputContainerColor
                ),
                keyboardOptions = KeyboardOptions.Default.copy(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (message.isNotBlank()) {
                            onMessageSend(message)
                            message = ""
                        } else {
                            showError = true
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (message.isNotBlank()) {
                        onMessageSend(message)
                        message = ""
                    } else {
                        showError = true
                    }
                },
                enabled = !isSending && message.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (!isSending && message.isNotBlank()) ColorUserMessage else Color.LightGray
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (showError) {
            Text(
                text = "Message cannot be empty!",
                color = Color.Red,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 24.dp, bottom = 4.dp),
                fontWeight = FontWeight.W500
            )
        }
    }
}