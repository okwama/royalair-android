package com.cit.airlogix.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.data.model.LoyaltyHistoryItem
import com.cit.airlogix.R
import com.cit.airlogix.ui.viewmodel.LoyaltyViewModel

private val BronzeColor = Color(0xFFCD7F32)
private val SilverColor = Color(0xFF9E9E9E)
private val GoldColor = Color(0xFFFFD700)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AirlogixClubScreen(viewModel: LoyaltyViewModel, onBack: () -> Unit) {
    val info by viewModel.info.collectAsState()
    val history by viewModel.history.collectAsState()
    val loading by viewModel.loading.collectAsState()

    val tierColor =
            when {
                info?.tier?.contains("gold", true) == true -> GoldColor
                info?.tier?.contains("silver", true) == true -> SilverColor
                else -> BronzeColor
            }

    Scaffold(
            topBar = {
                TopAppBar(
                        title = { Text(stringResource(R.string.airlogix_club)) },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                            }
                        }
                )
            }
    ) { padding ->
        if (loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .padding(padding)
                                .verticalScroll(rememberScrollState())
        ) {
            // Tier card
            Box(
                    modifier =
                            Modifier.fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(28.dp),
                    contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                            modifier =
                                    Modifier.size(80.dp)
                                            .background(tierColor.copy(0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                    ) {
                        Icon(
                                Icons.Default.EmojiEvents,
                                null,
                                tint = tierColor,
                                modifier = Modifier.size(44.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                            text = (info?.tier ?: "Bronze").uppercase(),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tierColor
                    )
                    Text(stringResource(R.string.points_label, info?.points ?: 0), fontSize = 16.sp, color = Color.White)
                    info?.pointsToNextTier?.let { needed ->
                        Spacer(Modifier.height(8.dp))
                        Text(
                                stringResource(R.string.points_to_next_tier, needed, info?.nextTier ?: "next tier"),
                                fontSize = 13.sp,
                                color = Color.White.copy(0.7f)
                        )
                        Spacer(Modifier.height(8.dp))
                        val total = (info?.points ?: 0) + needed
                        LinearProgressIndicator(
                                progress = {
                                    if (total > 0) (info?.points?.toFloat() ?: 0f) / total else 0f
                                },
                                modifier = Modifier.fillMaxWidth(0.8f).height(6.dp),
                                color = tierColor
                        )
                    }
                }
            }

            // Benefits
            info?.benefits?.let { benefits ->
                Spacer(Modifier.height(20.dp))
                Text(
                        stringResource(R.string.your_benefits),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(8.dp))
                ElevatedCard(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(8.dp)) {
                        benefits.forEachIndexed { i, benefit ->
                            ListItem(
                                    leadingContent = {
                                        Icon(
                                                Icons.Default.Star,
                                                null,
                                                tint = tierColor,
                                                modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    headlineContent = { Text(benefit) }
                            )
                            if (i < benefits.lastIndex)
                                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                        }
                    }
                }
            }

            // History
            if (history.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text(
                        stringResource(R.string.points_history),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(8.dp))
                ElevatedCard(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(8.dp)) {
                        history.forEachIndexed { i, item ->
                            HistoryRow(item)
                            if (i < history.lastIndex)
                                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HistoryRow(item: LoyaltyHistoryItem) {
    val isEarn = item.type == "earn"
    ListItem(
            headlineContent = { Text(item.description, fontSize = 14.sp) },
            supportingContent = {
                Text(
                        item.createdAt,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                )
            },
            trailingContent = {
                Text(
                        text = "${if (isEarn) "+" else "-"}${item.points}",
                        fontWeight = FontWeight.Bold,
                        color = if (isEarn) Color(0xFF00C853) else MaterialTheme.colorScheme.error,
                        fontSize = 14.sp
                )
            }
    )
}
