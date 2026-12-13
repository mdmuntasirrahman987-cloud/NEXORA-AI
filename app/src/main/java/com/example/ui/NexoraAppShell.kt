package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.NexoraWorkspace
import com.example.ui.components.GlassCard
import com.example.ui.components.NexoraLogoMark
import com.example.ui.components.WorkspaceHeroHeader
import com.example.ui.screens.AgentStudioScreen
import com.example.ui.screens.MainChatScreen
import com.example.ui.screens.PlatformScreenRouter
import com.example.ui.screens.SpecializedLabRouterScreen
import com.example.ui.viewmodel.NexoraViewModel
import kotlinx.coroutines.launch

private fun iconForWorkspace(ws: NexoraWorkspace): ImageVector = when (ws) {
    NexoraWorkspace.CHAT -> Icons.Rounded.ChatBubble
    NexoraWorkspace.AGENTS -> Icons.Rounded.SmartToy
    NexoraWorkspace.RESEARCH -> Icons.Rounded.Science
    NexoraWorkspace.CREATIVE -> Icons.Rounded.Palette
    NexoraWorkspace.CODING -> Icons.Rounded.Code
    NexoraWorkspace.STUDY -> Icons.Rounded.School
    NexoraWorkspace.DOCS -> Icons.Rounded.Description
    NexoraWorkspace.DATA -> Icons.Rounded.BarChart
    NexoraWorkspace.LANGUAGE -> Icons.Rounded.Translate
    NexoraWorkspace.VOICE -> Icons.Rounded.Mic
    NexoraWorkspace.WORKSPACE -> Icons.Rounded.FolderSpecial
    NexoraWorkspace.MODELS -> Icons.Rounded.Psychology
    NexoraWorkspace.INTEGRATIONS -> Icons.Rounded.Hub
    NexoraWorkspace.USAGE -> Icons.Rounded.Analytics
    NexoraWorkspace.SETTINGS -> Icons.Rounded.Settings
    NexoraWorkspace.ADMIN -> Icons.Rounded.AdminPanelSettings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexoraAppShell(
    viewModel: NexoraViewModel,
    onSignOut: () -> Unit
) {
    val selectedWorkspace by viewModel.selectedWorkspace.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val systemConfig by viewModel.systemConfig.collectAsStateWithLifecycle()

    var showLabsDirectory by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    // BackHandler closes drawer, Labs directory, or returns to Main AI Chat
    BackHandler(enabled = drawerState.isOpen || showLabsDirectory || selectedWorkspace != NexoraWorkspace.CHAT) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            showLabsDirectory -> showLabsDirectory = false
            else -> viewModel.selectWorkspace(NexoraWorkspace.CHAT)
        }
    }

    val drawerContent: @Composable () -> Unit = {
        ModalDrawerSheet(modifier = Modifier.width(290.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NexoraLogoMark(size = 32.dp)
                Column {
                    Text("NEXORA AI", style = MaterialTheme.typography.titleLarge)
                    Text("Multi-Mind Ecosystem", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
            HorizontalDivider()
            LazyColumn(
                modifier = Modifier.fillMaxHeight(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(NexoraWorkspace.entries) { ws ->
                    if (ws == NexoraWorkspace.ADMIN && !viewModel.isAdminUser) {
                        return@items
                    }
                    NavigationDrawerItem(
                        icon = { Icon(iconForWorkspace(ws), contentDescription = null) },
                        label = { Text(ws.title) },
                        selected = !showLabsDirectory && selectedWorkspace == ws,
                        onClick = {
                            showLabsDirectory = false
                            viewModel.selectWorkspace(ws)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !isExpanded,
            drawerContent = drawerContent
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpanded) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.height(12.dp))
                        NexoraLogoMark(size = 32.dp)
                        Spacer(Modifier.height(16.dp))
                        listOf(
                            NexoraWorkspace.CHAT,
                            NexoraWorkspace.AGENTS,
                            NexoraWorkspace.RESEARCH,
                            NexoraWorkspace.CODING,
                            NexoraWorkspace.CREATIVE,
                            NexoraWorkspace.WORKSPACE,
                            NexoraWorkspace.MODELS,
                            NexoraWorkspace.SETTINGS
                        ).forEach { ws ->
                            NavigationRailItem(
                                selected = !showLabsDirectory && selectedWorkspace == ws,
                                onClick = {
                                    showLabsDirectory = false
                                    viewModel.selectWorkspace(ws)
                                },
                                icon = { Icon(iconForWorkspace(ws), contentDescription = ws.title) },
                                label = { Text(ws.title.split(" ").first()) }
                            )
                        }
                    }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            ),
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_drawer_button")
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = "Open navigation menu")
                                }
                            },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NexoraLogoMark(size = 24.dp)
                                    Text(
                                        text = if (showLabsDirectory) "AI Labs & Tools" else selectedWorkspace.title,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!isExpanded) {
                            NavigationBar(windowInsets = WindowInsets.navigationBars) {
                                NavigationBarItem(
                                    selected = !showLabsDirectory && selectedWorkspace == NexoraWorkspace.CHAT,
                                    onClick = {
                                        showLabsDirectory = false
                                        viewModel.selectWorkspace(NexoraWorkspace.CHAT)
                                    },
                                    icon = { Icon(Icons.Rounded.ChatBubble, contentDescription = "Chat") },
                                    label = { Text("Chat") }
                                )
                                NavigationBarItem(
                                    selected = !showLabsDirectory && selectedWorkspace == NexoraWorkspace.AGENTS,
                                    onClick = {
                                        showLabsDirectory = false
                                        viewModel.selectWorkspace(NexoraWorkspace.AGENTS)
                                    },
                                    icon = { Icon(Icons.Rounded.SmartToy, contentDescription = "Agents") },
                                    label = { Text("Agents") }
                                )
                                NavigationBarItem(
                                    selected = showLabsDirectory || selectedWorkspace in listOf(
                                        NexoraWorkspace.RESEARCH,
                                        NexoraWorkspace.CREATIVE,
                                        NexoraWorkspace.CODING,
                                        NexoraWorkspace.STUDY,
                                        NexoraWorkspace.DOCS,
                                        NexoraWorkspace.DATA,
                                        NexoraWorkspace.LANGUAGE,
                                        NexoraWorkspace.VOICE
                                    ),
                                    onClick = { showLabsDirectory = true },
                                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = "Labs") },
                                    label = { Text("Labs") }
                                )
                                NavigationBarItem(
                                    selected = !showLabsDirectory && selectedWorkspace == NexoraWorkspace.WORKSPACE,
                                    onClick = {
                                        showLabsDirectory = false
                                        viewModel.selectWorkspace(NexoraWorkspace.WORKSPACE)
                                    },
                                    icon = { Icon(Icons.Rounded.FolderSpecial, contentDescription = "Memory") },
                                    label = { Text("Memory") }
                                )
                                NavigationBarItem(
                                    selected = !showLabsDirectory && selectedWorkspace == NexoraWorkspace.SETTINGS,
                                    onClick = {
                                        showLabsDirectory = false
                                        viewModel.selectWorkspace(NexoraWorkspace.SETTINGS)
                                    },
                                    icon = { Icon(Icons.Rounded.Settings, contentDescription = "Settings") },
                                    label = { Text("Settings") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (systemConfig.maintenanceNotice.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = systemConfig.maintenanceNotice,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            if (showLabsDirectory) {
                                LabsDirectoryScreen(
                                    onSelectLab = { ws ->
                                        showLabsDirectory = false
                                        viewModel.selectWorkspace(ws)
                                    }
                                )
                            } else {
                                when (selectedWorkspace) {
                                    NexoraWorkspace.CHAT -> MainChatScreen(
                                        viewModel = viewModel,
                                        onOpenIntegrations = { viewModel.selectWorkspace(NexoraWorkspace.INTEGRATIONS) }
                                    )
                                    NexoraWorkspace.AGENTS -> AgentStudioScreen(viewModel = viewModel)
                                    NexoraWorkspace.RESEARCH,
                                    NexoraWorkspace.CREATIVE,
                                    NexoraWorkspace.CODING,
                                    NexoraWorkspace.STUDY,
                                    NexoraWorkspace.DOCS,
                                    NexoraWorkspace.DATA,
                                    NexoraWorkspace.LANGUAGE,
                                    NexoraWorkspace.VOICE -> SpecializedLabRouterScreen(
                                        workspace = selectedWorkspace,
                                        viewModel = viewModel
                                    )
                                    NexoraWorkspace.WORKSPACE,
                                    NexoraWorkspace.MODELS,
                                    NexoraWorkspace.INTEGRATIONS,
                                    NexoraWorkspace.USAGE,
                                    NexoraWorkspace.SETTINGS,
                                    NexoraWorkspace.ADMIN -> PlatformScreenRouter(
                                        workspace = selectedWorkspace,
                                        viewModel = viewModel,
                                        onSignOut = onSignOut
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabsDirectoryScreen(onSelectLab: (NexoraWorkspace) -> Unit) {
    val labs = remember {
        listOf(
            NexoraWorkspace.RESEARCH,
            NexoraWorkspace.CREATIVE,
            NexoraWorkspace.CODING,
            NexoraWorkspace.STUDY,
            NexoraWorkspace.DOCS,
            NexoraWorkspace.DATA,
            NexoraWorkspace.LANGUAGE,
            NexoraWorkspace.VOICE,
            NexoraWorkspace.MODELS,
            NexoraWorkspace.INTEGRATIONS,
            NexoraWorkspace.USAGE
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WorkspaceHeroHeader(
            title = "Specialized AI Labs",
            subtitle = "Choose a purpose-built studio powered by Nexora Multi-Mind routing",
            badge = "ALL WORKSPACES"
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(labs) { ws ->
                GlassCard(
                    onClick = { onSelectLab(ws) },
                    accentBorder = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = iconForWorkspace(ws),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(ws.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        ws.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
