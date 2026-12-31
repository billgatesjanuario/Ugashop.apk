package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.ui.components.ProductPhoto
import com.example.ui.components.ShopAvatarBadge
import com.example.ui.components.VerifiedSellerBadge
import com.example.ui.theme.DangerRed
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopCreamBg
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.WhatsAppGreen
import com.example.util.FormatUtils
import com.example.util.VoiceNoteHelper
import com.example.util.VoiceNotePlayer
import com.example.util.VoiceNoteRecorder
import kotlinx.coroutines.delay

@Composable
fun ChatScreen(
    threads: List<ChatThread>,
    activeThreadId: String?,
    onSelectThread: (String?) -> Unit,
    onSendMessage: (threadId: String, text: String) -> Unit,
    onSendVoiceNote: (threadId: String, audioUri: String, durationSec: Int) -> Unit = { _, _, _ -> },
) {
    val activeThread = threads.firstOrNull { it.id == activeThreadId }

    if (activeThread != null) {
        BackHandler { onSelectThread(null) }
        ChatConversationView(
            thread = activeThread,
            onBack = { onSelectThread(null) },
            onSendMessage = { text -> onSendMessage(activeThread.id, text) },
            onSendVoiceNote = { audioUri, durationSec ->
                onSendVoiceNote(activeThread.id, audioUri, durationSec)
            },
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
                text = "Message or send voice notes to shops across Uganda",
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
                        ShopAvatarBadge(
                            shopName = thread.shopName,
                            avatarUri = thread.sellerAvatarUri,
                            isVerified = thread.isVerified,
                            size = 52.dp,
                            modifier = Modifier.testTag("chat_list_shop_icon_${thread.id}"),
                        )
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
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
                                    text = if (lastMessage.audioUri != null) {
                                        "Voice note (${VoiceNoteHelper.formatDuration(lastMessage.audioDurationSec)})"
                                    } else {
                                        lastMessage.text
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UgashopMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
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
    onSendVoiceNote: (audioUri: String, durationSec: Int) -> Unit,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    var draft by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var voiceError by remember { mutableStateOf<String?>(null) }
    var playingMessageId by remember { mutableStateOf<String?>(null) }

    val voiceRecorder = remember(appContext) { VoiceNoteRecorder(appContext) }
    val voicePlayer = remember { VoiceNotePlayer() }
    val listState = rememberLazyListState()

    val quickReplies = listOf(
        "Is this still available?",
        "What is your lowest price?",
        "Can you deliver today?",
    )

    DisposableEffect(Unit) {
        onDispose {
            voiceRecorder.stopAndDiscard()
            voicePlayer.stop()
        }
    }

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.animateScrollToItem(thread.messages.lastIndex)
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (isRecording) {
                delay(1000L)
                recordingSeconds += 1
            }
        } else {
            recordingSeconds = 0
        }
    }

    fun startVoiceRecording() {
        voiceError = null
        voicePlayer.stop()
        playingMessageId = null
        val startResult = voiceRecorder.start()
        if (startResult.isSuccess) {
            isRecording = true
        } else {
            isRecording = false
            voiceError = "Could not start microphone recording on this device."
        }
    }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startVoiceRecording()
        } else {
            voiceError = "Microphone permission is required to record voice notes."
        }
    }

    fun togglePlayVoiceNote(message: ChatMessage) {
        val path = message.audioUri ?: return
        voiceError = null
        if (playingMessageId == message.id && voicePlayer.isPlaying(path)) {
            voicePlayer.stop()
            playingMessageId = null
        } else {
            playingMessageId = message.id
            voicePlayer.play(
                filePath = path,
                onCompleted = { playingMessageId = null },
                onError = { err ->
                    playingMessageId = null
                    voiceError = err
                },
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UgashopCreamBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .testTag("chat_conversation_screen"),
    ) {
        // Compact Top Action Bar
        Surface(
            color = UgashopSurface,
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to chats",
                        tint = UgashopInk,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.shopName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = UgashopInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Seller Chat",
                        style = MaterialTheme.typography.labelSmall,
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
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .testTag("chat_whatsapp_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "WhatsApp",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "WhatsApp",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Prominent Shop Face Hero Card — shown FIRST directly above the chat messages
        Surface(
            color = UgashopSurface,
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            shadowElevation = 3.dp,
            border = BorderStroke(0.5.dp, UgashopBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_shop_hero_card"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ShopAvatarBadge(
                    shopName = thread.shopName,
                    avatarUri = thread.sellerAvatarUri,
                    isVerified = thread.isVerified,
                    size = 64.dp,
                    modifier = Modifier.testTag("chat_hero_shop_face"),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = thread.shopName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = UgashopInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (thread.isVerified) {
                        VerifiedSellerBadge(compact = true)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = UgashopMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = thread.locationArea,
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Item currently being discussed
                Surface(
                    color = UgashopPeachSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, UgashopOrange.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_item_strip"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProductPhoto(
                            imageUrl = thread.productImageUrl,
                            category = "Electronics",
                            contentDescription = thread.productName,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chatting about this item",
                                style = MaterialTheme.typography.labelSmall,
                                color = UgashopMuted,
                            )
                            Text(
                                text = thread.productName,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                color = UgashopInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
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
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(thread.messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromMe) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    if (!msg.isFromMe) {
                        ShopAvatarBadge(
                            shopName = thread.shopName,
                            avatarUri = thread.sellerAvatarUri,
                            isVerified = thread.isVerified,
                            size = 32.dp,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("chat_msg_shop_icon_${msg.id}"),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isFromMe) 16.dp else 4.dp,
                            bottomEnd = if (msg.isFromMe) 4.dp else 16.dp,
                        ),
                        color = if (msg.isFromMe) UgashopOrange else UgashopSurface,
                        border = if (msg.isFromMe) null else BorderStroke(0.5.dp, UgashopBorder),
                        modifier = Modifier.widthIn(max = 268.dp),
                    ) {
                        if (msg.audioUri != null) {
                            VoiceNoteMessageBubble(
                                message = msg,
                                isPlaying = playingMessageId == msg.id,
                                onTogglePlay = { togglePlayVoiceNote(msg) },
                            )
                        } else {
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
        }

        // Inline voice error banner
        if (!voiceError.isNullOrBlank()) {
            Surface(
                color = Color(0xFFFEE2E2),
                border = BorderStroke(1.dp, DangerRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("chat_voice_error_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = voiceError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRed,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { voiceError = null }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss error",
                            tint = DangerRed,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Quick Replies
        if (!isRecording) {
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // Input Bar (bottom nav is hidden in active conversation)
        Surface(
            color = UgashopSurface,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, if (isRecording) DangerRed else UgashopBorder),
        ) {
            if (isRecording) {
                val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
                val dotAlpha by pulseTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 0.25f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 600),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "dot_alpha",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("chat_voice_recording_bar"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            voiceRecorder.stopAndDiscard()
                            isRecording = false
                        },
                        modifier = Modifier.testTag("chat_voice_cancel_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Cancel voice note",
                            tint = DangerRed,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(DangerRed),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Recording ${VoiceNoteHelper.formatDuration(recordingSeconds)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DangerRed,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            isRecording = false
                            val recorded = voiceRecorder.stopAndSave()
                            if (recorded != null) {
                                onSendVoiceNote(recorded.filePath, recorded.durationSec)
                            } else {
                                voiceError = "Voice note was too short. Hold and speak before sending."
                            }
                        },
                        modifier = Modifier.testTag("chat_voice_send_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(UgashopOrange),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send voice note",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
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
                    if (draft.isBlank()) {
                        IconButton(
                            onClick = {
                                if (VoiceNoteHelper.hasAudioPermission(context)) {
                                    startVoiceRecording()
                                } else {
                                    recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.testTag("chat_voice_record_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(UgashopOrange),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = "Record voice note",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else {
                        IconButton(
                            onClick = {
                                onSendMessage(draft)
                                draft = ""
                            },
                            modifier = Modifier.testTag("chat_send_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(UgashopOrange),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send message",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceNoteMessageBubble(
    message: ChatMessage,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
) {
    val contentColor = if (message.isFromMe) Color.White else UgashopInk
    val secondaryColor = if (message.isFromMe) Color.White.copy(alpha = 0.8f) else UgashopMuted
    val barHeights = remember { listOf(8, 16, 12, 22, 14, 20, 10, 18, 24, 14, 11, 16) }

    Column(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("chat_voice_bubble_${message.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier.testTag("chat_voice_play_${message.id}"),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (message.isFromMe) Color.White.copy(alpha = 0.24f) else UgashopOrange.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
                        tint = if (message.isFromMe) Color.White else UgashopOrange,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    barHeights.forEach { heightDp ->
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(heightDp.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isPlaying) contentColor else contentColor.copy(alpha = 0.65f)
                                ),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Voice note • ${VoiceNoteHelper.formatDuration(message.audioDurationSec)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = secondaryColor,
                    )
                    Text(
                        text = message.timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                    )
                }
            }
        }
    }
}
