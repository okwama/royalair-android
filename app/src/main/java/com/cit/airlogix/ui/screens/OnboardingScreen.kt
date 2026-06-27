package com.cit.airlogix.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import com.cit.airlogix.data.local.SessionManager
import com.cit.airlogix.R
import kotlinx.coroutines.launch

private val GradientStart = Color(0xFF8B4789)
private val GradientEnd = Color(0xFFD4145A)

@Composable
fun OnboardingScreen(sessionManager: SessionManager, onFinished: () -> Unit) {
    val scope = rememberCoroutineScope()

    Box(
            modifier =
                    Modifier.fillMaxSize()
                            .background(
                                    Brush.verticalGradient(
                                            listOf(
                                                    MaterialTheme.colorScheme.background,
                                                    MaterialTheme.colorScheme.background.copy(0.9f)
                                            )
                                    )
                            ),
            contentAlignment = Alignment.Center
    ) {
        Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                        modifier =
                                Modifier.size(88.dp)
                                        .background(
                                                Brush.radialGradient(
                                                        listOf(GradientStart, GradientEnd)
                                                ),
                                                CircleShape
                                        ),
                        contentAlignment = Alignment.Center
                ) {
                    Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Airlogix Logo",
                            modifier =
                                    Modifier.size(92.dp)
                                            .clip(RoundedCornerShape(26.dp)),
                            contentScale = ContentScale.Fit
                    )
                }

                Spacer(Modifier.height(24.dp))

                Text(
                        text = stringResource(R.string.welcome_to_airlogix),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                Text(
                        text = stringResource(R.string.onboarding_desc),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(0.7f)
                )
            }

            Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OnboardingBullet(
                        icon = Icons.Default.FlightTakeoff,
                        title = stringResource(R.string.onboarding_bullet1_title),
                        body = stringResource(R.string.onboarding_bullet1_body)
                )
                OnboardingBullet(
                        icon = Icons.Default.Star,
                        title = stringResource(R.string.onboarding_bullet2_title),
                        body = stringResource(R.string.onboarding_bullet2_body)
                )
                OnboardingBullet(
                        icon = Icons.Default.Lock,
                        title = stringResource(R.string.onboarding_bullet3_title),
                        body = stringResource(R.string.onboarding_bullet3_body)
                )
            }

            Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                        onClick = {
                            scope.launch {
                                sessionManager.setOnboardingCompleted(true)
                                onFinished()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor =
                                                Brush.horizontalGradient(
                                                                listOf(GradientStart, GradientEnd)
                                                        )
                                                        .let { brush ->
                                                            Color.Unspecified.copy() // placeholder; gradient applied via Box
                                                        }
                                ),
                        contentPadding = PaddingValues()
                ) {
                    Box(
                            modifier =
                                    Modifier.fillMaxSize()
                                            .background(
                                                    Brush.horizontalGradient(
                                                            listOf(GradientStart, GradientEnd)
                                                    ),
                                                    RoundedCornerShape(16.dp)
                                            ),
                            contentAlignment = Alignment.Center
                    ) {
                        Text(
                                text = stringResource(R.string.continue_label),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                        )
                    }
                }

                Text(
                        text = stringResource(R.string.onboarding_footer),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(0.6f)
                )
            }
        }
    }
}

@Composable
private fun OnboardingBullet(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        title: String,
        body: String
) {
    Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 1.dp
    ) {
        Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                    modifier =
                            Modifier.size(40.dp)
                                    .background(
                                            Brush.linearGradient(
                                                    listOf(GradientStart, GradientEnd)
                                            ),
                                            CircleShape
                                    ),
                    contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                        body,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

