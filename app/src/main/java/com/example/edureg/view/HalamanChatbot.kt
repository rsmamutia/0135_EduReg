package com.example.edureg.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.modeldata.ChatMessageItem
import com.example.edureg.ui.theme.BlueContainer
import com.example.edureg.ui.theme.BluePrimary
import com.example.edureg.ui.theme.SlateVariant
import com.example.edureg.view.route.DestinasiChatbot
import com.example.edureg.viewmodel.ChatbotViewModel
import com.example.edureg.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanChatbot(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatbotViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiChatbot.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            state.errorMessage?.let {
                MessageBanner(it, isError = true, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }

            if (state.suggestions.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.suggestions) { suggestion ->
                        AssistChip(
                            onClick = { viewModel.sendMessage(suggestion) },
                            label = { Text(suggestion) }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        onQuickReplyClick = { viewModel.sendMessage(it) }
                    )
                }
                if (state.isSending) {
                    item {
                        Text(
                            "EduReg Assistant sedang mengetik...",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.inputText,
                    onValueChange = viewModel::updateInput,
                    placeholder = { Text("Tulis pertanyaan PPDB...") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )
                FilledIconButton(
                    onClick = { viewModel.sendMessage() },
                    enabled = state.inputText.isNotBlank() && !state.isSending
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim")
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessageItem,
    onQuickReplyClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (message.isUser) BluePrimary else SlateVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                text = message.text.replace("**", ""),
                color = if (message.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp)
            )
        }
        if (!message.isUser && message.quickReplies.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(message.quickReplies) { qr ->
                    SuggestionChip(
                        onClick = { onQuickReplyClick(qr) },
                        label = { Text(qr) },
                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = BlueContainer)
                    )
                }
            }
        }
    }
}
