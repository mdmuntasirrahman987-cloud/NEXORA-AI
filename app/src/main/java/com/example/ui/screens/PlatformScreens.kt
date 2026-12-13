package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.ModelRegistryAndRouter
import com.example.ai.ToolRegistry
import com.example.data.model.AiProviderType
import com.example.data.model.MemoryCategory
import com.example.data.model.MemoryEntry
import com.example.data.model.NexoraWorkspace
import com.example.data.model.RoutingMode
import com.example.ui.components.GlassCard
import com.example.ui.components.RichMarkdownText
import com.example.ui.components.WorkspaceHeroHeader
import com.example.ui.theme.LocalNexoraColors
import com.example.ui.viewmodel.NexoraViewModel

@Composable
fun PlatformScreenRouter(
    workspace: NexoraWorkspace,
    viewModel: NexoraViewModel,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (workspace) {
        NexoraWorkspace.WORKSPACE -> PersonalWorkspaceAndMemoryScreen(viewModel, modifier)
        NexoraWorkspace.MODELS -> ModelExplorerScreen(viewModel, modifier)
        NexoraWorkspace.INTEGRATIONS -> IntegrationHubScreen(viewModel, modifier)
        NexoraWorkspace.USAGE -> UsageAnalyticsScreen(viewModel, modifier)
        NexoraWorkspace.SETTINGS -> UserSettingsScreen(viewModel, onSignOut, modifier)
        NexoraWorkspace.ADMIN -> AdminDashboardScreen(viewModel, modifier)
        else -> PersonalWorkspaceAndMemoryScreen(viewModel, modifier)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalWorkspaceAndMemoryScreen(viewModel: NexoraViewModel, modifier: Modifier) {
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val items by viewModel.workspaceItems.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var editingMemory by remember { mutableStateOf<MemoryEntry?>(null) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WorkspaceHeroHeader(
            title = "Personal Workspace",
            subtitle = "User-controlled AI memory & saved lab artifacts",
            badge = "CLOUD MEMORY"
        )
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Memory (${memories.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Artifacts (${items.size})") })
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search memory or saved artifacts") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (tab == 0) {
            Button(
                onClick = { editingMemory = MemoryEntry() },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("Add Memory Entry")
            }
            val filtered = memories.filter {
                search.isBlank() || it.title.contains(search, true) || it.content.contains(search, true)
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { mem ->
                    GlassCard(accentBorder = mem.pinned, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mem.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(mem.title, style = MaterialTheme.typography.titleMedium)
                            }
                            Row {
                                IconButton(onClick = { viewModel.saveMemory(mem.copy(pinned = !mem.pinned)) }) {
                                    Icon(Icons.Rounded.PushPin, contentDescription = "Toggle pin")
                                }
                                IconButton(onClick = { viewModel.deleteMemory(mem.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete memory")
                                }
                            }
                        }
                        Text(mem.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            val filtered = items.filter {
                search.isBlank() || it.title.contains(search, true) || it.content.contains(search, true)
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { item ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.workspace, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                            }
                            IconButton(onClick = { viewModel.deleteWorkspaceArtifact(item.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete artifact")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        RichMarkdownText(markdown = item.content.take(800))
                    }
                }
            }
        }
    }

    if (editingMemory != null) {
        var title by remember { mutableStateOf(editingMemory!!.title) }
        var content by remember { mutableStateOf(editingMemory!!.content) }
        var cat by remember { mutableStateOf(MemoryCategory.FACT) }

        AlertDialog(
            onDismissRequest = { editingMemory = null },
            title = { Text("Save Personal Memory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MemoryCategory.entries.forEach { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c.label) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Memory Content") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveMemory(editingMemory!!.copy(category = cat.name, title = title, content = content))
                        editingMemory = null
                    },
                    enabled = title.isNotBlank() && content.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingMemory = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelExplorerScreen(viewModel: NexoraViewModel, modifier: Modifier) {
    val selectedModelId by viewModel.selectedModelId.collectAsStateWithLifecycle()
    val routingMode by viewModel.routingMode.collectAsStateWithLifecycle()
    val keys by viewModel.providerKeys.collectAsStateWithLifecycle()
    val ext = LocalNexoraColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            WorkspaceHeroHeader(
                title = "Model Explorer & Router",
                subtitle = "Intelligent task-aware routing across Gemini & configured providers",
                badge = "MODEL REGISTRY"
            )
        }
        item {
            GlassCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
                Text("Routing Policy", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoutingMode.entries.forEach { mode ->
                        FilterChip(selected = routingMode == mode, onClick = { viewModel.setRoutingMode(mode) }, label = { Text(mode.label) })
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(routingMode.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
        items(ModelRegistryAndRouter.allModels) { m ->
            val available = keys.hasKeyFor(m.provider)
            GlassCard(
                onClick = { viewModel.selectModel(m.id) },
                accentBorder = selectedModelId == m.id,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.displayName, style = MaterialTheme.typography.titleMedium)
                        Text("${m.provider.displayName} • ${m.tierLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = if (available) ext.statusHealthy.copy(alpha = 0.2f) else ext.statusWarning.copy(alpha = 0.2f)
                    ) {
                        Text(
                            if (available) "Ready" else "Key Required",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(m.description, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Context: ${m.contextWindowTokens / 1000}k • Latency: ~${m.avgLatencyMs}ms • Vision: ${m.supportsVision} • Cost/1k: $${m.estCostPer1kOutputUsd}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun IntegrationHubScreen(viewModel: NexoraViewModel, modifier: Modifier) {
    val keys by viewModel.providerKeys.collectAsStateWithLifecycle()
    val ext = LocalNexoraColors.current
    var editingProvider by remember { mutableStateOf<AiProviderType?>(null) }
    var calcExpr by remember { mutableStateOf("(128 * 4.5) + 42") }
    var calcOutput by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            WorkspaceHeroHeader(
                title = "Integration Hub",
                subtitle = "Provider health, local API key configuration & extensible tool registry",
                badge = "PROVIDERS & TOOLS"
            )
        }
        items(AiProviderType.entries) { p ->
            val configured = keys.hasKeyFor(p)
            GlassCard(accentBorder = configured, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(p.keyHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (!p.requiresUserApiKey) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = ext.statusHealthy)
                    } else {
                        OutlinedButton(onClick = { editingProvider = p }) {
                            Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text(if (configured) "Update Key" else "Add Key")
                        }
                    }
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Deterministic Calculator Tool Tester", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = calcExpr,
                        onValueChange = { calcExpr = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(onClick = {
                        calcOutput = runCatching { ToolRegistry.evaluateMathExpression(calcExpr).toString() }
                            .getOrElse { "Error: ${it.message}" }
                    }) { Text("Run") }
                }
                calcOutput?.let {
                    Spacer(Modifier.height(6.dp))
                    Text("Result: $it", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        items(ToolRegistry.tools) { tool ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tool.name, style = MaterialTheme.typography.titleSmall)
                    AssistChip(
                        onClick = {},
                        label = { Text(if (tool.requiresApproval) "Approval Gate" else "Auto Safe") }
                    )
                }
                Text(tool.description, style = MaterialTheme.typography.bodySmall)
                Text(
                    "ID: ${tool.id} • Timeout: ${tool.timeoutMs / 1000}s • Input: ${tool.inputSchema}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }

    if (editingProvider != null) {
        val prov = editingProvider!!
        var keyDraft by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { editingProvider = null },
            title = { Text("Configure ${prov.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Keys are stored strictly in device-local DataStore and sent only to ${prov.displayName} over HTTPS.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = keyDraft,
                        onValueChange = { keyDraft = it },
                        label = { Text("API Key") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveProviderApiKey(prov.id, keyDraft)
                    editingProvider = null
                }) { Text("Save Key") }
            },
            dismissButton = { TextButton(onClick = { editingProvider = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun UsageAnalyticsScreen(viewModel: NexoraViewModel, modifier: Modifier) {
    val logs by viewModel.usageLogs.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()

    val totalTokens = logs.sumOf { it.inputTokens + it.outputTokens }
    val totalSpend = logs.sumOf { it.estimatedCostUsd }
    val avgLatency = if (logs.isEmpty()) 0L else logs.map { it.latencyMs }.average().toLong()
    val budget = (profile?.dailyBudgetUsd ?: 5.0).coerceAtLeast(0.01)

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            WorkspaceHeroHeader(
                title = "Usage Analytics",
                subtitle = "Real-time token consumption, latency telemetry & budget guardrails",
                badge = "TELEMETRY"
            )
        }
        item {
            GlassCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Requests", style = MaterialTheme.typography.labelSmall)
                        Text("${logs.size}", style = MaterialTheme.typography.headlineMedium)
                    }
                    Column {
                        Text("Tokens", style = MaterialTheme.typography.labelSmall)
                        Text("$totalTokens", style = MaterialTheme.typography.headlineMedium)
                    }
                    Column {
                        Text("Avg Latency", style = MaterialTheme.typography.labelSmall)
                        Text("${avgLatency}ms", style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Estimated Spend: $${"%.4f".format(totalSpend)} / $${"%.2f".format(budget)}", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (totalSpend / budget).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        items(logs, key = { it.id }) { log ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${log.modelId} (${log.workspace})", style = MaterialTheme.typography.titleSmall)
                    Text(log.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Text(
                    "In: ${log.inputTokens} • Out: ${log.outputTokens} • ${log.latencyMs}ms • $${"%.5f".format(log.estimatedCostUsd)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun UserSettingsScreen(
    viewModel: NexoraViewModel,
    onSignOut: () -> Unit,
    modifier: Modifier
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val exportedJson by viewModel.exportedJson.collectAsStateWithLifecycle()

    var budgetSlider by remember(profile?.dailyBudgetUsd) {
        mutableFloatStateOf((profile?.dailyBudgetUsd ?: 5.0).toFloat())
    }
    var confirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            WorkspaceHeroHeader(
                title = "User Settings",
                subtitle = profile?.email ?: viewModel.currentUserEmail,
                badge = "ACCOUNT & PRIVACY"
            )
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Futuristic Dark Theme", style = MaterialTheme.typography.titleMedium)
                        Text("Obsidian & electric violet surface palette", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = darkTheme, onCheckedChange = { viewModel.setDarkTheme(it) })
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Personal AI Memory", style = MaterialTheme.typography.titleMedium)
                        Text("Inject saved preferences into conversations", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = profile?.memoryEnabled ?: true,
                        onCheckedChange = { viewModel.setMemoryEnabled(it) }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Daily Budget Alert: $${"%.2f".format(budgetSlider)}", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = budgetSlider,
                    onValueChange = { budgetSlider = it },
                    onValueChangeFinished = { viewModel.setDailyBudget(budgetSlider.toDouble()) },
                    valueRange = 1f..50f
                )
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { viewModel.exportUserData() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Export My Cloud Data (JSON)")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Sign Out")
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Delete Cloud Account Data")
                }
            }
        }
    }

    if (exportedJson != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearExportedJson() },
            title = { Text("Exported User Data") },
            text = {
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    item { Text(exportedJson.orEmpty(), style = MaterialTheme.typography.labelSmall) }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearExportedJson() }) { Text("Close") }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete All Cloud Data?") },
            text = { Text("This permanently deletes your conversations, agents, memories, and telemetry logs from Firestore.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        viewModel.deleteAllUserData(onComplete = onSignOut)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete Permanently") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminDashboardScreen(viewModel: NexoraViewModel, modifier: Modifier) {
    val config by viewModel.systemConfig.collectAsStateWithLifecycle()
    val usage by viewModel.usageLogs.collectAsStateWithLifecycle()
    var defaultModel by remember(config.defaultModelId) { mutableStateOf(config.defaultModelId) }
    var rpm by remember(config.maxRequestsPerMinute) { mutableStateOf(config.maxRequestsPerMinute.toString()) }
    var timeoutSec by remember(config.agentExecutionTimeoutSec) { mutableStateOf(config.agentExecutionTimeoutSec.toString()) }
    var allowKeys by remember(config.allowCustomProviderKeys) { mutableStateOf(config.allowCustomProviderKeys) }
    var notice by remember(config.maintenanceNotice) { mutableStateOf(config.maintenanceNotice) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            WorkspaceHeroHeader(
                title = "Admin Console",
                subtitle = "Role-gated system configuration, rate limits & audit overview",
                badge = "RBAC ADMIN"
            )
        }
        if (!viewModel.isAdminUser) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text("Administrator Access Restricted", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "System configuration writes are enforced by Firestore Security Rules and restricted to verified admin accounts.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            item {
                GlassCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = defaultModel, onValueChange = { defaultModel = it }, label = { Text("Default Global Model ID") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = rpm, onValueChange = { rpm = it }, label = { Text("Rate Limit (req/min)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = timeoutSec, onValueChange = { timeoutSec = it }, label = { Text("Agent Timeout (sec)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = notice, onValueChange = { notice = it }, label = { Text("Maintenance Banner Notice") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Allow Custom User API Keys")
                        Switch(checked = allowKeys, onCheckedChange = { allowKeys = it })
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            viewModel.saveSystemConfig(
                                config.copy(
                                    defaultModelId = defaultModel,
                                    maxRequestsPerMinute = rpm.toLongOrNull() ?: 60L,
                                    agentExecutionTimeoutSec = timeoutSec.toLongOrNull() ?: 45L,
                                    allowCustomProviderKeys = allowKeys,
                                    maintenanceNotice = notice
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Deploy System Configuration") }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Recent Error & Audit Logs", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    val errors = usage.filter { it.status != "SUCCESS" }
                    if (errors.isEmpty()) {
                        Text("All recent model calls succeeded cleanly.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        errors.take(10).forEach { err ->
                            Text("${err.modelId}: ${err.status} - ${err.errorMessage.orEmpty()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
