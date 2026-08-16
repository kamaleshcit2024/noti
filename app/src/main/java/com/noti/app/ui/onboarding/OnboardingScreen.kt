package com.noti.app.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.noti.app.ui.settings.FocusMode
import com.noti.app.ui.settings.SettingsViewModel
import kotlinx.coroutines.launch

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val settingsState by viewModel.uiState.collectAsState()
    
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var focusMode by remember { mutableStateOf(FocusMode.BALANCED) }
    val selectedApps = remember { mutableStateListOf<String>() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                userScrollEnabled = false
            ) { page ->
                when (page) {
                    0 -> OnboardingStep1(name, role, { name = it }, { role = it })
                    1 -> OnboardingStep2(focusMode) { focusMode = it }
                    2 -> OnboardingStep3(settingsState.installedApps, selectedApps)
                    3 -> OnboardingStep4 {
                        viewModel.completeOnboarding(name, role, focusMode, selectedApps.toList())
                        onComplete()
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Page Indicator
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) { index ->
                        val color = if (pagerState.currentPage == index) 
                            MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        Surface(
                            modifier = Modifier.size(8.dp),
                            shape = androidx.compose.foundation.shape.CircleShape,
                            color = color
                        ) {}
                    }
                }

                if (pagerState.currentPage < 3) {
                    Button(
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                        enabled = if (pagerState.currentPage == 0) name.isNotBlank() else true
                    ) {
                        Text("Next")
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingStep1(name: String, role: String, onNameChange: (String) -> Unit, onRoleChange: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Text("Welcome to NOTI", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text("Let's personalize your AI assistant. First, who are you?", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Your Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = role,
            onValueChange = onRoleChange,
            label = { Text("Your Role (e.g. Student, Manager)") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun OnboardingStep2(selected: FocusMode, onSelect: (FocusMode) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Primary Focus", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("What's most important to you during the day?", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))
        FocusMode.entries.forEach { mode ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = selected == mode, onClick = { onSelect(mode) })
                Text(mode.label, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
fun OnboardingStep3(allApps: List<com.noti.app.ui.settings.AppInfo>, selectedApps: MutableList<String>) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("High Priority Apps", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Which apps should always get your attention?", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        
        var searchQuery by remember { mutableStateOf("") }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search Apps") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(Modifier.height(8.dp))

        val filteredApps = if (searchQuery.isBlank()) allApps else allApps.filter { it.name.contains(searchQuery, ignoreCase = true) }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = selectedApps.contains(app.packageName),
                        onCheckedChange = { if (it) selectedApps.add(app.packageName) else selectedApps.remove(app.packageName) }
                    )
                    Text(app.name, modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun OnboardingStep4(onFinish: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Ready to go!", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text(
            "NOTI will now start learning your notification patterns. The more you interact, the smarter it gets.",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(48.dp))
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Start Using NOTI")
        }
    }
}
