package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.ModelRegistryAndRouter
import com.example.data.model.AiAgent
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.data.model.NexoraWorkspace
import com.example.data.model.RoutingMode
import com.example.ui.components.GlassCard
import com.example.ui.components.ModelRouterPill
import com.example.ui.components.NexoraAvatarImage
import com.example.ui.components.NexoraOrbLoading
import com.example.ui.components.RichMarkdownText
import com.example.ui.state.UiState
import com.example.ui.theme.LocalNexoraColors
import com.example.ui.viewmodel.NexoraViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainChatScreen(
    viewModel: NexoraViewModel,
    onOpenIntegrations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val activeConvId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val streamingText by viewModel.streamingText.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val chatNotice by viewModel.chatNotice.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val selectedModelId by viewModel.selectedModelId.collectAsStateWithLifecycle()
    val routingMode by viewModel.routingMode.collectAsStateWithLifecycle()
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val activeAgentId by viewModel.activeAgentId.collectAsStateWithLifecycle()

    var composerText by remember { mutableStateOf("") }
    val attachedBitmaps = remember { mutableStateListOf<Bitmap>() }
    var attachedDocName by remember { mutableStateOf<String?>(null) }
    var attachedDocText by remember { mutableStateOf<String?>(null) }

    var showHistorySheet by remember { mutableStateOf(false) }
    var showModelSheet by remember { mutableStateOf(false) }
    var showAgentSheet by remember { mutableStateOf(false) }
    var editingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var editDraft by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, streamingText) {
        if (messages.isNotEmpty() || streamingText != null) {
            val target = (messages.size + if (streamingText != null) 1 else 0).coerceAtLeast(1) - 1
            listState.animateScrollToItem(target)
        }
    }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.US
            }
        }
        tts = instance
        onDispose {
            instance.stop()
            instance.shutdown()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                attachedBitmaps.add(bmp)
            }
        }
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val name = queryFileName(context, uri) ?: "document.txt"
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                val text = bytes.decodeToString().take(20_000)
                attachedDocName = name
                attachedDocText = text
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            composerText = if (composerText.isBlank()) spoken else "$composerText $spoken"
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Nexora AI")
            }
            runCatching { speechLauncher.launch(intent) }
        }
    }

    val currentModelSpec = remember(selectedModelId) { ModelRegistryAndRouter.findModel(selectedModelId) }
    val activeAgent = remember(agents, activeAgentId) { agents.firstOrNull { it.id == activeAgentId } }
    val ext = LocalNexoraColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                ModelRouterPill(
                    modelName = currentModelSpec.displayName,
                    routingLabel = routingMode.label,
                    onClick = { showModelSheet = true }
                )
                Surface(
                    onClick = { showAgentSheet = true },
                    shape = RoundedCornerShape(50),
                    color = if (activeAgent != null) MaterialTheme.colorScheme.tertiaryContainer
                    else ext.glassSurface,
                    border = BorderStroke(1.dp, ext.glassBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SmartToy,
                            contentDescription = "Select agent mode",
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = activeAgent?.name?.take(12) ?: "Agent",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }
            }

            Row {
                IconButton(
                    onClick = { showHistorySheet = true },
                    modifier = Modifier.testTag("chat_history_button")
                ) {
                    Icon(Icons.Rounded.History, contentDescription = "Conversation history")
                }
                IconButton(
                    onClick = { viewModel.startNewConversation(NexoraWorkspace.CHAT) },
                    modifier = Modifier.testTag("new_chat_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.new_chat))
                }
            }
        }

        if (!chatNotice.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.11f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Text(
                    text = chatNotice.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        if (!chatError.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = chatError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    if (chatError.orEmpty().contains("Integration Hub", ignoreCase = true)) {
                        TextButton(onClick = onOpenIntegrations) { Text("Configure") }
                    }
                    IconButton(onClick = { viewModel.clearChatError() }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss error", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Conversation Messages or Welcome Hub
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (messages.isEmpty() && streamingText == null) {
                ChatEmptyWelcome(
                    activeAgent = activeAgent,
                    onPickStarter = { prompt ->
                        viewModel.sendChatMessage(prompt)
                    }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages, key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                        ChatMessageBubble(
                            message = msg,
                            onCopy = { clipboard.setText(AnnotatedString(msg.content)) },
                            onEdit = {
                                editingMessage = msg
                                editDraft = msg.content
                            },
                            onRegenerate = { viewModel.regenerateLastResponse() },
                            onBranch = { viewModel.branchConversationFrom(msg) },
                            onSpeak = {
                                tts?.speak(msg.content.take(1500), TextToSpeech.QUEUE_FLUSH, null, msg.id)
                            }
                        )
                    }

                    if (streamingText != null) {
                        item(key = "streaming_bubble") {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                accentBorder = true
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    NexoraOrbLoading(size = 26.dp)
                                    Text(
                                        text = if (streamingText.isNullOrBlank()) "Synthesizing…" else "Streaming response",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (!streamingText.isNullOrBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    RichMarkdownText(markdown = streamingText.orEmpty())
                                }
                            }
                        }
                    }
                }
            }
        }

        // Attachment Preview Bar
        if (attachedBitmaps.isNotEmpty() || attachedDocName != null) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                items(attachedBitmaps) { bmp ->
                    Box {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Attached image",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(MaterialTheme.shapes.small)
                                .border(1.dp, ext.glassBorder, MaterialTheme.shapes.small),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            onClick = { attachedBitmaps.remove(bmp) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove image", modifier = Modifier.padding(2.dp))
                        }
                    }
                }
                if (attachedDocName != null) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = ext.glassSurface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(attachedDocName.orEmpty(), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Remove attachment",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            attachedDocName = null
                                            attachedDocText = null
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Composer
        Surface(
            shape = MaterialTheme.shapes.large,
            color = ext.glassSurface,
            border = BorderStroke(1.dp, ext.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = composerText,
                    onValueChange = { composerText = it },
                    placeholder = { Text(stringResource(R.string.composer_placeholder)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_composer_input"),
                    maxLines = 5,
                    shape = MaterialTheme.shapes.medium
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = stringResource(R.string.attach_image))
                        }
                        IconButton(
                            onClick = {
                                docPickerLauncher.launch(arrayOf("text/*", "application/json", "text/csv"))
                            }
                        ) {
                            Icon(Icons.Rounded.AttachFile, contentDescription = stringResource(R.string.attach_file))
                        }
                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(
                                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                        )
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Nexora AI")
                                    }
                                    runCatching { speechLauncher.launch(intent) }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = stringResource(R.string.voice_input))
                        }
                    }

                    if (isGenerating) {
                        Surface(
                            onClick = { viewModel.stopGeneration() },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp).testTag("stop_generation_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Stop,
                                    contentDescription = stringResource(R.string.stop_generation),
                                    tint = MaterialTheme.colorScheme.onError
                                )
                            }
                        }
                    } else {
                        Surface(
                            onClick = {
                                val imgs = attachedBitmaps.toList()
                                val docN = attachedDocName
                                val docT = attachedDocText
                                val prompt = composerText
                                composerText = ""
                                attachedBitmaps.clear()
                                attachedDocName = null
                                attachedDocText = null
                                viewModel.sendChatMessage(prompt, imgs, docN, docT)
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp).testTag("send_message_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = stringResource(R.string.send_message),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Conversation History Sheet
    if (showHistorySheet) {
        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            ConversationHistorySheetContent(
                state = conversationsState,
                activeConvId = activeConvId,
                onSelect = {
                    viewModel.selectConversation(it.id)
                    showHistorySheet = false
                },
                onPin = { viewModel.togglePinConversation(it) },
                onArchive = { viewModel.toggleArchiveConversation(it) },
                onDelete = { viewModel.deleteConversation(it.id) }
            )
        }
    }

    // Model & Router Sheet
    if (showModelSheet) {
        ModalBottomSheet(onDismissRequest = { showModelSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Intelligent Model Router", style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RoutingMode.entries) { mode ->
                        FilterChip(
                            selected = routingMode == mode,
                            onClick = { viewModel.setRoutingMode(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                }
                Text("Select Model", style = MaterialTheme.typography.titleMedium)
                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ModelRegistryAndRouter.allModels.filter { !it.supportsImageGen }) { m ->
                        val selected = m.id == selectedModelId
                        GlassCard(
                            onClick = {
                                viewModel.selectModel(m.id)
                                showModelSheet = false
                            },
                            accentBorder = selected,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.displayName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${m.provider.displayName} • ${m.tierLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Text("~${m.avgLatencyMs}ms", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Agent Selector Sheet
    if (showAgentSheet) {
        ModalBottomSheet(onDismissRequest = { showAgentSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select Active Agent Persona", style = MaterialTheme.typography.titleLarge)
                GlassCard(
                    onClick = {
                        viewModel.setActiveAgent(null)
                        showAgentSheet = false
                    },
                    accentBorder = activeAgentId == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Standard Nexora Core", style = MaterialTheme.typography.titleMedium)
                    Text("Balanced general multimodal intelligence", style = MaterialTheme.typography.bodySmall)
                }
                agents.forEach { ag ->
                    GlassCard(
                        onClick = {
                            viewModel.setActiveAgent(ag.id)
                            showAgentSheet = false
                        },
                        accentBorder = activeAgentId == ag.id,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${ag.avatarEmoji} ${ag.name}", style = MaterialTheme.typography.titleMedium)
                        Text(ag.roleTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Edit Message Dialog
    if (editingMessage != null) {
        AlertDialog(
            onDismissRequest = { editingMessage = null },
            title = { Text("Edit Message") },
            text = {
                OutlinedTextField(
                    value = editDraft,
                    onValueChange = { editDraft = it },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 6
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        editingMessage?.let { viewModel.editMessage(it, editDraft) }
                        editingMessage = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingMessage = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ChatEmptyWelcome(
    activeAgent: AiAgent?,
    onPickStarter: (String) -> Unit
) {
    val starters = listOf(
        "Design a zero-trust microservices architecture with rate limiting",
        "Compare Kotlin Coroutines Flow vs RxJava with code examples",
        "Create a 4-week AI engineering study roadmap",
        "Summarize key breakthroughs in multimodal reasoning models"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NexoraAvatarImage(size = 72.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = activeAgent?.let { "${it.avatarEmoji} ${it.name}" } ?: "NEXORA AI Core",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = activeAgent?.roleTitle ?: stringResource(R.string.tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(20.dp))
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starters.forEach { s ->
                GlassCard(
                    onClick = { onPickStarter(s) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(s, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onRegenerate: () -> Unit,
    onBranch: () -> Unit,
    onSpeak: () -> Unit
) {
    val isUser = message.role == "user"
    val ext = LocalNexoraColors.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = if (isUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else ext.glassSurface,
            border = BorderStroke(
                1.dp,
                if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else ext.glassBorder
            ),
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        NexoraAvatarImage(size = 24.dp)
                        Text(
                            text = message.modelUsed.ifBlank { "Nexora AI" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        if (message.latencyMs > 0) {
                            Text(
                                text = "• ${message.latencyMs}ms • ${message.tokenCount} tok",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (!message.attachmentSummary.isNullOrBlank()) {
                    Text(
                        text = "📎 ${message.attachmentSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                if (isUser) {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    RichMarkdownText(markdown = message.content)
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(15.dp))
                    }
                    if (isUser) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(15.dp))
                        }
                    } else {
                        IconButton(onClick = onSpeak, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Speak response", modifier = Modifier.size(15.dp))
                        }
                        IconButton(onClick = onRegenerate, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Regenerate", modifier = Modifier.size(15.dp))
                        }
                        IconButton(onClick = onBranch, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.CallSplit, contentDescription = "Branch conversation", modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationHistorySheetContent(
    state: UiState<List<Conversation>>,
    activeConvId: String?,
    onSelect: (Conversation) -> Unit,
    onPin: (Conversation) -> Unit,
    onArchive: (Conversation) -> Unit,
    onDelete: (Conversation) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Conversation History", style = MaterialTheme.typography.titleLarge)
            FilterChip(
                selected = showArchived,
                onClick = { showArchived = !showArchived },
                label = { Text(if (showArchived) "Archived" else "Active") }
            )
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text(stringResource(R.string.search_chats)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        when (state) {
            is UiState.Loading -> NexoraOrbLoading(label = "Loading synced threads…")
            is UiState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                val filtered = state.data
                    .filter { it.archived == showArchived }
                    .filter {
                        search.isBlank() ||
                            it.title.contains(search, ignoreCase = true) ||
                            it.lastMessagePreview.contains(search, ignoreCase = true)
                    }
                    .sortedByDescending { it.pinned }

                if (filtered.isEmpty()) {
                    Text(
                        "No conversations match your filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.id }) { conv ->
                            GlassCard(
                                onClick = { onSelect(conv) },
                                accentBorder = conv.id == activeConvId,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = (if (conv.pinned) "📌 " else "") + conv.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = conv.lastMessagePreview.ifBlank { conv.workspace },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onPin(conv) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.PushPin, contentDescription = "Pin", modifier = Modifier.size(17.dp))
                                        }
                                        IconButton(onClick = { onArchive(conv) }, modifier = Modifier.size(34.dp)) {
                                            Icon(
                                                if (conv.archived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                                contentDescription = "Archive",
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDelete(conv) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(17.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun queryFileName(context: android.content.Context, uri: Uri): String? {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) return cursor.getString(idx)
    }
    return uri.lastPathSegment
}
