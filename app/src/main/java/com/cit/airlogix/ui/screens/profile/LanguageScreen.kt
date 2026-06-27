package com.cit.airlogix.ui.screens.profile

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.ui.viewmodel.PreferencesViewModel
import com.cit.airlogix.util.LocaleHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(viewModel: PreferencesViewModel, onBack: () -> Unit) {
    val selected by viewModel.selectedLanguageCode.collectAsState()
    val context = LocalContext.current
    var showRestartBanner by remember { mutableStateOf(false) }

    Scaffold(
            topBar = {
                TopAppBar(
                        title = { Text("Language") },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                            }
                        }
                )
            }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(
                    "Select your preferred language",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(0.6f)
            )
            Spacer(Modifier.height(16.dp))

            ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column {
                    viewModel.LANGUAGES.forEachIndexed { i, (code, name) ->
                        val isSelected = code == selected
                        ListItem(
                                headlineContent = {
                                    Column {
                                        Text(
                                                name,
                                                fontWeight =
                                                        if (isSelected) FontWeight.SemiBold
                                                        else FontWeight.Normal
                                        )
                                        Text(
                                                LocaleHelper.displayName(code),
                                                fontSize = 12.sp,
                                                color =
                                                        MaterialTheme.colorScheme.onSurface.copy(
                                                                0.5f
                                                        )
                                        )
                                    }
                                },
                                trailingContent = {
                                    if (isSelected)
                                            Icon(
                                                    Icons.Default.Check,
                                                    null,
                                                    tint = MaterialTheme.colorScheme.primary
                                            )
                                },
                                modifier =
                                        Modifier.clickable {
                                            viewModel.setLanguage(code)
                                            // Apply locale immediately
                                            LocaleHelper.wrap(context, code)
                                            showRestartBanner = true
                                        }
                        )
                        if (i < viewModel.LANGUAGES.lastIndex)
                                HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                    }
                }
            }

            // Restart banner
            if (showRestartBanner) {
                Spacer(Modifier.height(20.dp))
                ElevatedCard(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors =
                                CardDefaults.elevatedCardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                ) {
                    Row(
                            Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                                "Restart the app to apply the new language.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                                onClick = {
                                    // Restart the activity to apply locale
                                    (context as? Activity)?.recreate()
                                }
                        ) { Text("Restart Now") }
                    }
                }
            }
        }
    }
}
