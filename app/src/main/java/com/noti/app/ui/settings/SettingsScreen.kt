package com.noti.app.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.noti.app.R
import com.noti.app.data.local.entity.CustomPriorityType
import com.noti.app.domain.model.Priority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshNotificationAccess()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_noti_logo),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column {
                Text(
                    text = state.userName.ifBlank { "User" },
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = state.userEmail.ifBlank { "No email set" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        var nameText by remember(state.userName) { mutableStateOf(state.userName) }
        var emailText by remember(state.userEmail) { mutableStateOf(state.userEmail) }

        OutlinedTextField(
            value = nameText,
            onValueChange = { nameText = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = emailText,
            onValueChange = { emailText = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Button(
            onClick = { viewModel.saveProfile(nameText, emailText) },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Update Profile")
        }

        HorizontalDivider()

        Text(text = "Appearance", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Dark Mode", style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = state.isDarkMode ?: false,
                onCheckedChange = { viewModel.setDarkMode(it) }
            )
        }

        HorizontalDivider()

        Text(text = "Pro Features", style = MaterialTheme.typography.titleMedium)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Contextual Priority", style = MaterialTheme.typography.bodyMedium)
                        Text("Boost priorities based on location", style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(checked = true, onCheckedChange = {})
                }
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI Smart Replies", style = MaterialTheme.typography.bodyMedium)
                        Text("One-tap suggested replies", style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(checked = true, onCheckedChange = {})
                }
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notification Digests", style = MaterialTheme.typography.bodyMedium)
                        Text("Bundle low priority items", style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(checked = true, onCheckedChange = {})
                }
            }
        }

        HorizontalDivider()

        Text(text = "Locations", style = MaterialTheme.typography.titleMedium)
        
        state.locations.forEach { loc ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(loc.id, style = MaterialTheme.typography.bodyMedium)
                    Text(String.format("%.4f, %.4f", loc.latitude, loc.longitude), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        
        Button(onClick = { /* In a real app, open map picker */ }, modifier = Modifier.fillMaxWidth()) {
            Text("Set Home/Work Locations")
        }

        HorizontalDivider()

        Text(text = "Preferences", style = MaterialTheme.typography.titleMedium)

        var focusExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = focusExpanded,
            onExpandedChange = { focusExpanded = it }
        ) {
            OutlinedTextField(
                value = state.focusMode.label,
                onValueChange = {},
                readOnly = true,
                label = { Text("Primary Focus Mode") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = focusExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = focusExpanded, onDismissRequest = { focusExpanded = false }) {
                FocusMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = { Text(mode.label) },
                        onClick = {
                            viewModel.setFocusMode(mode)
                            focusExpanded = false
                        }
                    )
                }
            }
        }

        HorizontalDivider()

        Text(text = "Custom Priority Rules", style = MaterialTheme.typography.titleMedium)
        
        var showAddRule by remember { mutableStateOf(false) }
        
        state.customPriorities.forEach { rule ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${rule.type}: ${rule.value}", style = MaterialTheme.typography.bodyMedium)
                        Text("Priority: ${rule.priority}", style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = { viewModel.deleteCustomPriority(rule.id) }) {
                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { showAddRule = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Add New Rule")
        }

        if (showAddRule) {
            AddPriorityRuleDialog(
                onDismiss = { showAddRule = false },
                onAdd = { type, value, priority ->
                    viewModel.addCustomPriority(type, value, priority)
                    showAddRule = false
                }
            )
        }

        HorizontalDivider()

        Text(text = "Notification Access", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (state.hasNotificationAccess) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (state.hasNotificationAccess) Color(0xFF388E3C) else Color(0xFFF57C00)
                )
                Text(
                    text = if (state.hasNotificationAccess) "Granted" else "Not granted",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (!state.hasNotificationAccess) {
                Button(onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }) {
                    Text("Grant Access")
                }
            }
        }

        HorizontalDivider()

        Text(text = "LLM Configuration", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Enable AI Processing", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Send notifications to LLM for analysis",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = state.llmEnabled, onCheckedChange = viewModel::setLlmEnabled)
        }

        var apiKeyText by remember(state.apiKey) { mutableStateOf(state.apiKey) }
        OutlinedTextField(
            value = apiKeyText,
            onValueChange = { apiKeyText = it },
            label = { Text("API Key") },
            placeholder = { Text("sk-…") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                Button(
                    onClick = { viewModel.saveApiKey(apiKeyText) },
                    contentPadding = PaddingValues(
                        horizontal = 12.dp, vertical = 0.dp
                    )
                ) { Text("Save") }
            },
            singleLine = true
        )

        var providerExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = providerExpanded,
            onExpandedChange = { providerExpanded = it }
        ) {
            OutlinedTextField(
                value = state.selectedProvider.label,
                onValueChange = {},
                readOnly = true,
                label = { Text("AI Provider") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = providerExpanded, onDismissRequest = { providerExpanded = false }) {
                AiProvider.entries.forEach { provider ->
                    DropdownMenuItem(
                        text = { Text(provider.label) },
                        onClick = {
                            viewModel.setAiProvider(provider)
                            providerExpanded = false
                        }
                    )
                }
            }
        }

        var modelExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = modelExpanded,
            onExpandedChange = { modelExpanded = it }
        ) {
            OutlinedTextField(
                value = state.selectedModel,
                onValueChange = {},
                readOnly = true,
                label = { Text("Model") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = modelExpanded, onDismissRequest = { modelExpanded = false }) {
                val models = if (state.selectedProvider == AiProvider.OPENAI)
                    SettingsViewModel.OPENAI_MODELS else SettingsViewModel.HUGGING_FACE_MODELS
                models.forEach { model ->
                    DropdownMenuItem(
                        text = { Text(model) },
                        onClick = {
                            viewModel.selectModel(model)
                            modelExpanded = false
                        }
                    )
                }
            }
        }

        HorizontalDivider()

        Text(text = "Announcements", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Text-to-Speech", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Announce CRITICAL and HIGH priority items",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = state.ttsEnabled, onCheckedChange = viewModel::setTtsEnabled)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = viewModel::resetOnboarding,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)
        ) {
            Text("Reset Onboarding Flow")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPriorityRuleDialog(
    onDismiss: () -> Unit,
    onAdd: (CustomPriorityType, String, Priority) -> Unit
) {
    var type by remember { mutableStateOf(CustomPriorityType.KEYWORD) }
    var value by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.HIGH) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Priority Rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Type", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomPriorityType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t.name) }
                        )
                    }
                }
                
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text(if (type == CustomPriorityType.APP) "Package Name" else "Value/Keyword") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Target Priority", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Priority.CRITICAL, Priority.HIGH, Priority.MEDIUM).forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.name) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (value.isNotBlank()) onAdd(type, value, priority) }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
