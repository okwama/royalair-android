package com.cit.airlogix.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.data.model.AppNotification
import com.cit.airlogix.ui.viewmodel.NotificationsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(viewModel: NotificationsViewModel, onBack: () -> Unit) {
        val notifications by viewModel.notifications.collectAsState()
        val loading by viewModel.loading.collectAsState()
        val error by viewModel.error.collectAsState()

        Scaffold(
                topBar = {
                        TopAppBar(
                                title = { Text("Notifications") },
                                navigationIcon = {
                                        IconButton(onClick = onBack) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                        }
                                },
                                actions = {
                                        if (notifications.any { !it.isRead }) {
                                                TextButton(onClick = { viewModel.markAllRead() }) {
                                                        Text("Mark all read")
                                                }
                                        }
                                }
                        )
                }
        ) { padding ->
                when {
                        loading ->
                                Box(
                                        Modifier.fillMaxSize().padding(padding),
                                        contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                        error != null ->
                                Box(
                                        Modifier.fillMaxSize().padding(padding),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                        error ?: "Error loading notifications",
                                                        color = MaterialTheme.colorScheme.error
                                                )
                                                Spacer(Modifier.height(12.dp))
                                                Button(onClick = { viewModel.load() }) {
                                                        Text("Retry")
                                                }
                                        }
                                }
                        notifications.isEmpty() ->
                                Box(
                                        Modifier.fillMaxSize().padding(padding),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(
                                                        Icons.Default.NotificationsNone,
                                                        null,
                                                        modifier = Modifier.size(64.dp),
                                                        tint =
                                                                MaterialTheme.colorScheme.onSurface
                                                                        .copy(0.3f)
                                                )
                                                Spacer(Modifier.height(12.dp))
                                                Text(
                                                        "No notifications",
                                                        color =
                                                                MaterialTheme.colorScheme.onSurface
                                                                        .copy(0.5f)
                                                )
                                        }
                                }
                        else ->
                                LazyColumn(
                                        modifier = Modifier.fillMaxSize().padding(padding),
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                ) {
                                        items(notifications, key = { it.id }) { notification ->
                                                NotificationItem(
                                                        notification = notification,
                                                        onRead = {
                                                                viewModel.markRead(notification.id)
                                                        },
                                                        onDelete = {
                                                                viewModel.delete(notification.id)
                                                        }
                                                )
                                                HorizontalDivider(
                                                        modifier =
                                                                Modifier.padding(horizontal = 16.dp)
                                                )
                                        }
                                }
                }
        }
}

@Composable
private fun NotificationItem(
        notification: AppNotification,
        onRead: () -> Unit,
        onDelete: () -> Unit
) {
        val dismissState =
                rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.EndToStart) {
                                        onDelete()
                                        true
                                } else false
                        }
                )
        SwipeToDismissBox(
                state = dismissState,
                backgroundContent = {
                        Box(
                                Modifier.fillMaxSize().padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                        ) {
                                Icon(
                                        Icons.Default.Delete,
                                        null,
                                        tint = MaterialTheme.colorScheme.error
                                )
                        }
                }
        ) {
                ListItem(
                        modifier = Modifier.then(if (!notification.isRead) Modifier else Modifier),
                        leadingContent = {
                                Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color =
                                                if (!notification.isRead)
                                                        MaterialTheme.colorScheme.primary.copy(0.1f)
                                                else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                        Icon(
                                                if (!notification.isRead)
                                                        Icons.Default.Notifications
                                                else Icons.Default.NotificationsNone,
                                                null,
                                                tint =
                                                        if (!notification.isRead)
                                                                MaterialTheme.colorScheme.primary
                                                        else
                                                                MaterialTheme.colorScheme
                                                                        .onSurfaceVariant,
                                                modifier = Modifier.padding(8.dp).size(20.dp)
                                        )
                                }
                        },
                        headlineContent = {
                                Text(
                                        notification.title,
                                        fontWeight =
                                                if (!notification.isRead) FontWeight.SemiBold
                                                else FontWeight.Normal,
                                        fontSize = 15.sp
                                )
                        },
                        supportingContent = {
                                Column {
                                        Text(
                                                notification.message,
                                                fontSize = 13.sp,
                                                color =
                                                        MaterialTheme.colorScheme.onSurface.copy(
                                                                0.7f
                                                        )
                                        )
                                        Text(
                                                notification.createdAt,
                                                fontSize = 11.sp,
                                                color =
                                                        MaterialTheme.colorScheme.onSurface.copy(
                                                                0.4f
                                                        )
                                        )
                                }
                        },
                        trailingContent = {
                                if (!notification.isRead) {
                                        TextButton(
                                                onClick = onRead,
                                                contentPadding = PaddingValues(4.dp)
                                        ) { Text("Read", fontSize = 12.sp) }
                                }
                        }
                )
        }
}
