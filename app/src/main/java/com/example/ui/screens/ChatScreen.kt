package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatThread
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeach
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.WhatsAppGreen
import com.example.util.FormatUtils

@Composable
fun ChatScreen(
    threads: List<ChatThread>,
    activeThreadId: String?,
    onSelectThread: (String?) -> Unit,
    onSendMessage: (threadId: String, text: String) -> Unit,
) {
    val activeThread = threads.firstOrNull { it.id == activeThreadId }

    if (activeThread != null) {
        BackHandler { onSelectThread(null) }
        ChatConversationView(
            thread = activeThread,
            onBack = { onSelectThread(null) },
            onSendMessage = { text -> onSendMessage(activeThread.id, text) },
        )
    } else {
        ChatListView(
            threads = threads,
            onSelectThread = { onSelectThread(it.id) },
        )
    }
}

@Composable
private fun ChatListView(
    threads: List<ChatThread>,
    onSelectThread: (ChatThread) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("chat_list_screen"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = "Seller Chats",
                style = MaterialTheme.typography.headlineMedium,
                color = UgashopInk,
            )
            Text(
                text = "Message shops in Kampala & across Uganda",
                style = MaterialTheme.typography.bodySmall,
                color = UgashopMuted,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(threads, key = { it.id }) { thread ->
                val lastMessage = thread.messages.lastOrNull()
                Card(
                    onClick = { onSelectThread(thread) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = UgashopSurface),
                    border = BorderStroke(0.5.dp, UgashopBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_thread_${thread.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(UgashopPeach),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = UgashopOrange,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = thread.shopName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = UgashopInk,
                                )
                                if (thread.isVerified) {
                                    VerifiedSellerBadge(compact = true)
                                }
                            }
                            Text(
                                text = "${thread.productName} • ${FormatUtils.formatUgx(thread.productPriceUgx)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = UgashopOrange,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (lastMessage != null) {
                                Text(
                                    text = lastMessage.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UgashopMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Text(
                            text = lastMessage?.timeLabel ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = UgashopMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatConversationView(
    thread: ChatThread,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    val quickReplies = listOf(
        "Is this still available?",
        "What is your lowest price?",
        "Can you deliver today?",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("chat_conversation_screen"),
    ) {
        // Header
        Surface(
            color = UgashopSurface,
            shadowElevation = 2.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = UgashopInk)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = thread.shopName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = UgashopInk,
                            )
                            if (thread.isVerified) {
                                VerifiedSellerBadge(compact = true)
                            }
                        }
                        Text(
                            text = thread.locationArea,
                            style = MaterialTheme.typography.bodySmall,
                            color = UgashopMuted,
                        )
                    }
                    Surface(
                        onClick = {
                            FormatUtils.openWhatsApp(
                                context = context,
                                phoneNumber = thread.whatsappNumber,
                                message = "Hello ${thread.shopName}, I'm chatting about ${thread.productName} (${FormatUtils.formatUgx(thread.productPriceUgx)}) on Ugashop.",
                            )
                        },
                        shape = RoundedCornerShape(50),
                        color = WhatsAppGreen,
                        modifier = Modifier.padding(end = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }

                // Product Context Strip
                Surface(
                    color = UgashopPeachSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = thread.productName,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            color = UgashopInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = FormatUtils.formatUgx(thread.productPriceUgx),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = UgashopOrange,
                        )
                    }
                }
            }
        }

        // Messages
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(thread.messages, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isFromMe) Alignment.CenterEnd else Alignment.CenterStart,
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isFromMe) 16.dp else 4.dp,
                            bottomEnd = if (msg.isFromMe) 4.dp else 16.dp,
                        ),
                        color = if (msg.isFromMe) UgashopOrange else UgashopSurface,
                        border = if (msg.isFromMe) null else BorderStroke(0.5.dp, UgashopBorder),
                        modifier = Modifier.widthIn(max = 280.dp),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isFromMe) Color.White else UgashopInk,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = msg.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isFromMe) Color.White.copy(alpha = 0.8f) else UgashopMuted,
                            )
                        }
                    }
                }
            }
        }

        // Quick Replies
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(quickReplies) { chip ->
                Surface(
                    onClick = { onSendMessage(chip) },
                    shape = RoundedCornerShape(50),
                    color = UgashopSurface,
                    border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.4f)),
                ) {
                    Text(
                        text = chip,
                        style = MaterialTheme.typography.labelMedium,
                        color = UgashopOrange,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Input Bar (above floating nav bar)
        Surface(
            color = UgashopSurface,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 92.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, UgashopBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    cursorBrush = SolidColor(UgashopOrange),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = UgashopInk, fontSize = 14.sp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input"),
                    decorationBox = { inner ->
                        if (draft.isEmpty()) {
                            Text(
                                text = "Message ${thread.shopName}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = UgashopMuted,
                            )
                        }
                        inner()
                    },
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(UgashopOrange),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
