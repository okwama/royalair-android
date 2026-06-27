package com.cit.airlogix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.data.model.User

@Composable
fun ProfileScreen(user: User?, onNavigate: (String) -> Unit, onLogout: () -> Unit) {
        val scrollState = rememberScrollState()
        val brandColor = com.cit.airlogix.ui.theme.PrimaryRed

        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .background(Color(0xFFF5F5F5))
                                .verticalScroll(scrollState)
        ) {
                // ── HERO PROFILE CARD ───────────────────────────────────
                Box(
                        modifier =
                                Modifier.padding(20.dp)
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp))
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(brandColor)
                ) {
                        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                ) {
                                        Box(
                                                modifier =
                                                        Modifier.size(70.dp)
                                                                .clip(CircleShape)
                                                                .background(Color.White.copy(alpha = 0.2f))
                                                                .border(2.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                        ) {
                                                Text(
                                                        user?.firstName?.firstOrNull()?.toString()?.uppercase() ?: "?",
                                                        style = androidx.compose.ui.text.TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                )
                                        }

                                        Surface(
                                                color = Color.White.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(16.dp)
                                        ) {
                                                Text(
                                                        "${user?.memberClub ?: "Bronze"} Member",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 11.sp,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                        }
                                }

                                Spacer(Modifier.height(16.dp))

                                Text(
                                        "${user?.firstName ?: ""} ${user?.lastName ?: ""}".trim(),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                )
                                Text(
                                        user?.email ?: "",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 14.sp
                                )

                                Spacer(Modifier.weight(1f))

                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                ) {
                                        Column {
                                                Text("Points", color = Color.White.copy(0.7f), fontSize = 11.sp)
                                                Text("${user?.loyaltyPoints ?: 0}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        }
                                        TextButton(onClick = { onNavigate("profile/club") }) {
                                                Text("View Benefits", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                }
                        }
                }

                // ── MENU SECTIONS ──────────────────────────────────────────────────

                ProfileSection(
                        title = "ACCOUNT",
                        items = listOf(
                                ProfileItemData(Icons.Default.Person, "Personal Information", "profile/personal_info"),
                                ProfileItemData(Icons.Default.CreditCard, "Payment Methods", "profile/payment_methods"),
                                ProfileItemData(Icons.Default.Notifications, "Notifications", "profile/notifications"),
                                ProfileItemData(Icons.Default.Security, "Privacy & Security", "profile/privacy")
                        ),
                        onNavigate = onNavigate
                )

                ProfileSection(
                        title = "PREFERENCES",
                        items = listOf(
                                ProfileItemData(Icons.Default.Language, "Language", "profile/language"),
                                ProfileItemData(Icons.Default.AttachMoney, "Currency", "profile/currency")
                        ),
                        onNavigate = onNavigate
                )

                ProfileSection(
                        title = "SUPPORT",
                        items = listOf(
                                ProfileItemData(Icons.AutoMirrored.Filled.HelpOutline, "Help Center", "profile/help"),
                                ProfileItemData(Icons.Default.Info, "About", "profile/about")
                        ),
                        onNavigate = onNavigate
                )

                Spacer(Modifier.height(24.dp))

                Surface(
                        modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().clickable { onLogout() },
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.Red, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(16.dp))
                                Text("Sign Out", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                }

                Spacer(Modifier.height(40.dp))
        }
}

data class ProfileItemData(
        val icon: ImageVector,
        val title: String,
        val route: String
)

@Composable
private fun ProfileSection(title: String, items: List<ProfileItemData>, onNavigate: (String) -> Unit) {
        Column(modifier = Modifier.padding(top = 24.dp)) {
                Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )

                ElevatedCard(
                        modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                ) {
                        Column {
                                items.forEachIndexed { index, item ->
                                        Row(
                                                modifier = Modifier.fillMaxWidth().clickable { onNavigate(item.route) }.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                Icon(item.icon, null, tint = com.cit.airlogix.ui.theme.PrimaryRed, modifier = Modifier.size(20.dp))
                                                Spacer(Modifier.width(16.dp))
                                                Text(item.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                                Spacer(Modifier.weight(1f))
                                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
                                        }
                                        if (index < items.size - 1) {
                                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.2f))
                                        }
                                }
                        }
                }
        }
}
