package com.cit.airlogix.ui.screens.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
            topBar = {
                TopAppBar(
                        title = { Text(stringResource(R.string.about)) },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                            }
                        }
                )
            }
    ) { padding ->
        Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Airlogix Logo",
                    modifier = Modifier.size(96.dp).clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Fit
            )
            Text(stringResource(R.string.app_name), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                    stringResource(R.string.version_label),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(0.5f)
            )

            HorizontalDivider()

            Text(
                    stringResource(R.string.about_app_desc),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(0.7f)
            )

            ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(8.dp)) {
                    ListItem(
                            headlineContent = { Text(stringResource(R.string.website)) },
                            supportingContent = { Text("www.royalairsarl.com") }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                    ListItem(
                            headlineContent = { Text(stringResource(R.string.contact)) },
                            supportingContent = { Text("hello@royalairsarl.com") }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                    ListItem(
                            headlineContent = { Text(stringResource(R.string.build_label)) },
                            supportingContent = { Text("2024.1 · Release") }
                    )
                }
            }
        }
    }
}
