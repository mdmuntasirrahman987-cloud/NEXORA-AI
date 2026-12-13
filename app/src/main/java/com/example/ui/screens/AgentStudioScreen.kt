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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.ToolRegistry
import com.example.data.model.AgentRun
import com.example.data.model.AiAgent
import com.example.data.model.NexoraWorkspace
import com.example.ui.components.GlassCard
import com.example.ui.components.RichMarkdownText
import com.example.ui.components.WorkspaceHeroHeader
import com.example.ui.theme.LocalNexoraColors
import com.example.ui.viewmodel.NexoraViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgentStudioScreen(
    viewModel: NexoraViewModel,
    modifier: Modifier = Modifier
) {
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val runs by viewModel.agentRuns.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingAgent by remember { mutableStateOf<AiAgent?>(null) }
    var selectedAgentForMission by remember { mutableStateOf<AiAgent?>(null) }
    var missionObjective by remember { mutableStateOf("") }

    val marketplaceTemplates = remember {
        listOf(
            AiAgent(
                name = "Sentinel Security Auditor",
                roleTitle = "OWASP & Zero-Trust Reviewer",
                instructions = "Audit inputs, auth boundaries, and prompt injection defenses. Highlight risks and remediation steps.",
                avatarEmoji = "🛡️",
                modelId = "gemini-4-hydrogen",
                tools = listOf("code_sandbox_review", "report_generator"),
                requiresApprovalForSensitive = true,
                marketplacePublished = true
            ),
            AiAgent(
                name = "Polyglot Executive Brief",
                roleTitle = "Multilingual Market Intelligence",
                instructions = "Search live sources, translate insights, and compile executive comparison tables.",
                avatarEmoji = "🌐",
                modelId = "gemini-3.8-flash",
                tools = listOf("web_search", "translator", "summarizer", "report_generator"),
                requiresApprovalForSensitive = true,
                marketplacePublished = true
            ),
            AiAgent(
                name = "Quantum Study Coach",
                roleTitle = "Socratic STEM Tutor",
                instructions = "Break difficult concepts into first principles, verify calculations, and quiz the learner.",
                avatarEmoji = "🎓",
                modelId = "gemini-4-hydrogen",
                tools = listOf("calculator", "summarizer"),
                requiresApprovalForSensitive = false,
                marketplacePublished = true
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WorkspaceHeroHeader(
            title = "AI Agent Studio",
            subtitle = "Build custom autonomous minds with tool permissions & human approval gates",
            badge = "AUTONOMOUS ENGINE"
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Mission Runner") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("My Agents (${agents.size})") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Marketplace") })
        }

        when (selectedTab) {
            0 -> {
                val activeAgent = selectedAgentForMission ?: agents.firstOrNull()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
                            Text("Launch Autonomous Mission", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                agents.forEach { ag ->
                                    FilterChip(
                                        selected = activeAgent?.id == ag.id,
                                        onClick = { selectedAgentForMission = ag },
                                        label = { Text("${ag.avatarEmoji} ${ag.name}") }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = missionObjective,
                                onValueChange = { missionObjective = it },
                                label = { Text("Mission Objective") },
                                placeholder = { Text("e.g., Research solid-state battery trends and summarize key metrics") },
                                modifier = Modifier.fillMaxWidth().testTag("agent_objective_input"),
                                minLines = 2,
                                maxLines = 4
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (activeAgent != null && missionObjective.isNotBlank()) {
                                        viewModel.startAgentMission(activeAgent, missionObjective)
                                        missionObjective = ""
                                    }
                                },
                                enabled = activeAgent != null && missionObjective.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("launch_agent_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text("Generate Plan & Execute")
                            }
                        }
                    }

                    items(runs, key = { it.id }) { run ->
                        AgentRunCard(
                            run = run,
                            onApprove = { viewModel.approveAgentRun(run) },
                            onPause = { viewModel.pauseAgentRun(run) },
                            onCancel = { viewModel.cancelAgentRun(run) },
                            onSaveArtifact = {
                                viewModel.saveWorkspaceArtifact(
                                    NexoraWorkspace.AGENTS,
                                    "Agent: ${run.agentName}",
                                    run.finalOutput,
                                    listOf("agent", run.agentName)
                                )
                            }
                        )
                    }
                }
            }

            1 -> {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            editingAgent = AiAgent(
                                name = "",
                                roleTitle = "",
                                instructions = "",
                                avatarEmoji = "🤖",
                                tools = listOf("web_search", "summarizer")
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_agent_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text("Create Custom Agent")
                    }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(agents, key = { it.id }) { agent ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${agent.avatarEmoji} ${agent.name}", style = MaterialTheme.typography.titleMedium)
                                        Text(agent.roleTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    Row {
                                        IconButton(onClick = { editingAgent = agent }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit agent")
                                        }
                                        IconButton(onClick = { viewModel.deleteAgent(agent.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete agent")
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(agent.instructions, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                                Spacer(Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    agent.tools.forEach { t ->
                                        AssistChip(onClick = {}, label = { Text(t, style = MaterialTheme.typography.labelSmall) })
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(marketplaceTemplates) { tpl ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                            Text("${tpl.avatarEmoji} ${tpl.name}", style = MaterialTheme.typography.titleMedium)
                            Text(tpl.roleTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.height(6.dp))
                            Text(tpl.instructions, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    viewModel.saveAgent(tpl)
                                    selectedTab = 1
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Install to My Agents")
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingAgent != null) {
        AgentEditorDialog(
            initial = editingAgent!!,
            onDismiss = { editingAgent = null },
            onSave = { updated ->
                viewModel.saveAgent(updated)
                editingAgent = null
            }
        )
    }
}

@Composable
private fun AgentRunCard(
    run: AgentRun,
    onApprove: () -> Unit,
    onPause: () -> Unit,
    onCancel: () -> Unit,
    onSaveArtifact: () -> Unit
) {
    val ext = LocalNexoraColors.current
    val total = run.planSteps.size.coerceAtLeast(1)
    val progress = (run.completedSteps.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    GlassCard(
        accentBorder = run.status == "AWAITING_APPROVAL" || run.status == "EXECUTING",
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(run.agentName, style = MaterialTheme.typography.titleMedium)
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = when (run.status) {
                    "COMPLETED" -> ext.statusHealthy.copy(alpha = 0.2f)
                    "AWAITING_APPROVAL" -> ext.statusWarning.copy(alpha = 0.2f)
                    "FAILED", "CANCELLED" -> ext.statusError.copy(alpha = 0.2f)
                    else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                }
            ) {
                Text(
                    run.status,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(run.objective, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        run.planSteps.forEachIndexed { idx, step ->
            val done = idx < run.completedSteps.toInt()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = if (done) ext.statusHealthy else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${idx + 1}. $step",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (run.status == "AWAITING_APPROVAL") {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = ext.statusWarning.copy(alpha = 0.14f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ext.statusWarning, modifier = Modifier.size(18.dp))
                        Text("Human Approval Required", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        "Review the execution steps above before authorizing external tools.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onApprove, modifier = Modifier.weight(1f)) { Text("Approve & Run") }
                        OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    }
                }
            }
        } else if (run.status == "EXECUTING" || run.status == "PAUSED") {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (run.status == "EXECUTING") {
                    OutlinedButton(onClick = onPause) {
                        Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Pause")
                    }
                } else {
                    Button(onClick = onApprove) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Resume")
                    }
                }
                OutlinedButton(onClick = onCancel) {
                    Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Cancel")
                }
            }
        }

        if (run.finalOutput.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            RichMarkdownText(markdown = run.finalOutput)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onSaveArtifact) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(6.dp))
                Text("Save Report to Workspace")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AgentEditorDialog(
    initial: AiAgent,
    onDismiss: () -> Unit,
    onSave: (AiAgent) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var roleTitle by remember { mutableStateOf(initial.roleTitle) }
    var avatar by remember { mutableStateOf(initial.avatarEmoji) }
    var instructions by remember { mutableStateOf(initial.instructions) }
    var requireApproval by remember { mutableStateOf(initial.requiresApprovalForSensitive) }
    val selectedTools = remember { mutableStateListOf<String>().apply { addAll(initial.tools) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Create AI Agent" else "Edit AI Agent") },
        text = {
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = avatar,
                            onValueChange = { avatar = it.take(4) },
                            label = { Text("Icon") },
                            modifier = Modifier.weight(0.28f)
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Agent Name") },
                            modifier = Modifier.weight(0.72f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = roleTitle,
                        onValueChange = { roleTitle = it },
                        label = { Text("Role Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("System Instructions") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Human Approval Gate", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = requireApproval, onCheckedChange = { requireApproval = it })
                    }
                }
                item {
                    Text("Authorized Tools", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToolRegistry.tools.forEach { t ->
                            val active = t.id in selectedTools
                            FilterChip(
                                selected = active,
                                onClick = {
                                    if (active) selectedTools.remove(t.id) else selectedTools.add(t.id)
                                },
                                label = { Text(t.id) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            name = name,
                            roleTitle = roleTitle,
                            avatarEmoji = avatar,
                            instructions = instructions,
                            requiresApprovalForSensitive = requireApproval,
                            tools = selectedTools.toList()
                        )
                    )
                },
                enabled = name.isNotBlank() && instructions.isNotBlank()
            ) { Text("Save Agent") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
