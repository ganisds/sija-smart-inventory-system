package com.smkn7smg.sijainventory.feature.notification

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.*

// ─── Data models ──────────────────────────────────────────────────────────────

enum class NotifType(val icon: ImageVector, val label: String) {
    LOAN(Icons.Outlined.AssignmentReturn, "Peminjaman"),
    RETURN(Icons.Outlined.AssignmentTurnedIn, "Pengembalian"),
    APPROVAL(Icons.Outlined.CheckCircle, "Persetujuan"),
    OVERDUE(Icons.Outlined.Warning, "Terlambat"),
    SYSTEM(Icons.Outlined.Info, "Sistem")
}

data class NotificationUi(
    val id: String,
    val title: String,
    val body: String,
    val type: NotifType,
    val isRead: Boolean,
    val createdAt: Long
)

val sampleNotifs = listOf(
    NotificationUi("1", "Peminjaman Disetujui", "Laptop Asus VivoBook berhasil dipinjam. Harap kembalikan sebelum 20 Mar 2026.", NotifType.APPROVAL, false, System.currentTimeMillis() - 120_000),
    NotificationUi("2", "Pengajuan Diterima", "Pengajuan peminjaman Arduino Uno Rev3 Anda sedang diproses.", NotifType.LOAN, true, System.currentTimeMillis() - 3_600_000),
    NotificationUi("3", "Batas Waktu Hampir Habis", "Raspberry Pi 4 harus dikembalikan dalam 1 hari!", NotifType.OVERDUE, false, System.currentTimeMillis() - 86_400_000),
    NotificationUi("4", "Pengembalian Dikonfirmasi", "Switch Cisco 24 Port telah berhasil dikembalikan.", NotifType.RETURN, true, System.currentTimeMillis() - 2 * 86_400_000),
    NotificationUi("5", "Peminjaman Ditolak", "Stok Kabel UTP Cat6 tidak tersedia saat ini.", NotifType.LOAN, false, System.currentTimeMillis() - 3 * 86_400_000),
    NotificationUi("6", "Pembaruan Sistem", "Fitur notifikasi real-time kini tersedia.", NotifType.SYSTEM, true, System.currentTimeMillis() - 5 * 86_400_000),
)

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onBack: () -> Unit = {},
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Semua" to uiState.notifications.size, "Peminjaman" to uiState.loanCount)

    val displayedNotifs = remember(selectedTab, uiState.notifications) {
        if (selectedTab == 0) uiState.notifications
        else uiState.notifications.filter {
            it.type == NotifType.LOAN || it.type == NotifType.APPROVAL || it.type == NotifType.RETURN
        }
    }

    // Group by date header
    val grouped = remember(displayedNotifs) {
        displayedNotifs.groupBy { notif ->
            val cal = Calendar.getInstance().apply { timeInMillis = notif.createdAt }
            val today = Calendar.getInstance()
            val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            when {
                isSameDay(cal, today) -> "Hari Ini"
                isSameDay(cal, yesterday) -> "Kemarin"
                else -> SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id")).format(Date(notif.createdAt))
            }
        }.entries.toList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Notifikasi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    // Mark all as read
                    TextButton(
                        onClick = viewModel::markAllRead,
                        enabled = uiState.notifications.any { !it.isRead }
                    ) {
                        Text(
                            text = "Baca Semua",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (uiState.notifications.any { !it.isRead })
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab row
            TabRow(
                selectedTabIndex = selectedTab,
                divider = { HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant) }
            ) {
                tabs.forEachIndexed { index, (label, count) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(label)
                                if (count > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selectedTab == index)
                                            MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Text(
                                            text = count.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selectedTab == index)
                                                MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            if (uiState.isLoading) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            } else if (grouped.isEmpty()) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.NotificationsNone,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Belum ada notifikasi",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    grouped.forEach { (dateLabel, notifs) ->
                        // Date header
                        item(key = "header_$dateLabel") {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                        items(notifs, key = { it.id }) { notif ->
                            NotificationItem(
                                notif = notif,
                                onClick = { viewModel.markRead(notif.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Notification Item ────────────────────────────────────────────────────────

@Composable
private fun NotificationItem(
    notif: NotificationUi,
    onClick: () -> Unit
) {
    val iconColor = when (notif.type) {
        NotifType.APPROVAL -> MaterialTheme.colorScheme.primary
        NotifType.RETURN -> MaterialTheme.colorScheme.tertiary
        NotifType.OVERDUE -> MaterialTheme.colorScheme.error
        NotifType.LOAN -> MaterialTheme.colorScheme.secondary
        NotifType.SYSTEM -> MaterialTheme.colorScheme.outline
    }
    val iconContainerColor = when (notif.type) {
        NotifType.APPROVAL -> MaterialTheme.colorScheme.primaryContainer
        NotifType.RETURN -> MaterialTheme.colorScheme.tertiaryContainer
        NotifType.OVERDUE -> MaterialTheme.colorScheme.errorContainer
        NotifType.LOAN -> MaterialTheme.colorScheme.secondaryContainer
        NotifType.SYSTEM -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val relativeTime = remember(notif.createdAt) { formatRelativeTime(notif.createdAt) }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = if (!notif.isRead)
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        else MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = iconContainerColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = notif.type.icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Text
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = notif.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (!notif.isRead) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = notif.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Text(
                    text = relativeTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // Unread dot
            if (!notif.isRead) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

// ─── Helpers ──────────────────────────────────────────────────────────────────

private fun isSameDay(a: Calendar, b: Calendar): Boolean =
    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

private fun formatRelativeTime(timestamp: Long): String {
    val diffMs = System.currentTimeMillis() - timestamp
    val diffMin = diffMs / 60_000
    val diffHour = diffMin / 60
    val diffDay = diffHour / 24
    return when {
        diffMin < 1 -> "Baru saja"
        diffMin < 60 -> "$diffMin menit lalu"
        diffHour < 24 -> "$diffHour jam lalu"
        diffDay == 1L -> "Kemarin"
        else -> "$diffDay hari lalu"
    }
}