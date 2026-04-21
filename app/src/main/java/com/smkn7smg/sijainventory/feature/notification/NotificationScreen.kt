package com.smkn7smg.sijainventory.feature.notification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AssignmentReturn
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smkn7smg.sijainventory.ui.theme.Black80
import com.smkn7smg.sijainventory.ui.theme.StatusOverdue
import com.smkn7smg.sijainventory.ui.theme.White
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


enum class NotifType(
    val icon: ImageVector,
    val label: String,
    val iconTint: Color,
    val iconBackground: Color
) {
    APPROVAL(
        Icons.Outlined.CheckCircle, "Peminjaman",
        iconTint = Color(0xFF2E7D32), iconBackground = Color(0xFFE8F5E9)
    ),
    WARNING(
        Icons.Outlined.Warning, "Peminjaman",
        iconTint = Color(0xFF785900), iconBackground = Color(0xFFFFF8E1)
    ),
    OVERDUE(
        Icons.Outlined.Cancel, "Peminjaman",
        iconTint = Color(0xFFB71C1C), iconBackground = Color(0xFFFFEBEE)
    ),
    SYSTEM(
        Icons.Outlined.Notifications, "Sistem",
        iconTint = Color(0xFF185EA5), iconBackground = Color(0xFFE3F2FD)
    ),
    LOAN(
        Icons.Outlined.CheckCircle, "Peminjaman",
        iconTint = Color(0xFF2E7D32), iconBackground = Color(0xFFE8F5E9)
    ),
    RETURN(
        Icons.Outlined.AssignmentReturn, "Peminjaman",
        iconTint = Color(0xFF2E7D32), iconBackground = Color(0xFFE8F5E9)
    )
}

data class NotificationUi(
    val id: String,
    val title: String,
    val bodyPrefix: String,
    val itemName: String,
    val bodySuffix: String,
    val bodyFull: String,
    val type: NotifType,
    val isRead: Boolean,
    val createdAt: Long
)

val sampleNotifs = listOf(
    NotificationUi(
        "1",
        "Peminjaman Berhasil!",
        "Kamu telah meminjam ",
        "MikroTik RB951",
        ". Jan...",
        "Kamu telah meminjam MikroTik RB951. Jangan lupa kembalikan sebelum pukul 14:00 WIB ya!",
        NotifType.APPROVAL,
        false,
        System.currentTimeMillis() - 2 * 60_000
    ),
    NotificationUi(
        "2",
        "Waktu Hampir Habis!",
        "Sisa waktu peminjaman ",
        "Fusion Splicer",
        " ting...",
        "Sisa waktu peminjaman Fusion Splicer tinggal 30 menit lagi. Segera kembalikan ke lab.",
        NotifType.WARNING,
        true,
        System.currentTimeMillis() - 2 * 3_600_000
    ),
    NotificationUi(
        "3",
        "Peminjaman Terlambat!",
        "Batas waktu pengembalian ",
        "LAN Tester",
        " sud...",
        "Batas waktu pengembalian LAN Tester sudah lewat. Harap segera kembalikan dan hubungi admin.",
        NotifType.OVERDUE,
        false,
        System.currentTimeMillis() - 3 * 3_600_000
    ),
    NotificationUi(
        "4",
        "Update Stok Invtenaris",
        "5 unit ",
        "Arduino Uno R3",
        " baru saja ditambahk...",
        "5 unit Arduino Uno R3 baru saja ditambahkan ke inventaris lab. Stok kini tersedia untuk dipinjam.",
        NotifType.SYSTEM,
        false,
        System.currentTimeMillis() - 86_400_000
    ),
    NotificationUi(
        "5",
        "Peminjaman Berhasil!",
        "Kamu telah meminjam ",
        "MikroTik RB951",
        ". Jan...",
        "Kamu telah meminjam MikroTik RB951. Jangan lupa kembalikan sebelum pukul 14:00 WIB ya!",
        NotifType.LOAN,
        true,
        System.currentTimeMillis() - 86_400_000 - 3_600_000
    ),
    NotificationUi(
        "6",
        "Peminjaman Ditolak.",
        "Maaf, permintaan pinjam ",
        "Cisco Switch",
        " ditol...",
        "Maaf, permintaan pinjam Cisco Switch ditolak karena stok sedang tidak tersedia. Coba lagi nanti.",
        NotifType.OVERDUE,
        true,
        System.currentTimeMillis() - 86_400_000 - 7_200_000
    ),
    NotificationUi(
        "7",
        "Update Stok Invtenaris",
        "5 unit ",
        "Arduino Uno R3",
        " baru saja ditambahk...",
        "5 unit Arduino Uno R3 baru saja ditambahkan ke inventaris lab.",
        NotifType.SYSTEM,
        true,
        System.currentTimeMillis() - 86_400_000 - 10_800_000
    ),
    NotificationUi(
        "8",
        "Waktu Hampir Habis!",
        "Sisa waktu peminjaman ",
        "Fusion Splicer",
        " ting...",
        "Sisa waktu peminjaman Fusion Splicer tinggal 1 jam lagi.",
        NotifType.WARNING,
        false,
        System.currentTimeMillis() - 2 * 86_400_000
    ),
    NotificationUi(
        "9",
        "Update Stok Invtenaris",
        "5 unit ",
        "Arduino Uno R3",
        " baru saja ditambahk...",
        "5 unit Arduino Uno R3 baru saja ditambahkan ke inventaris.",
        NotifType.SYSTEM,
        false,
        System.currentTimeMillis() - 2 * 86_400_000 - 3_600_000
    ),
)


private enum class NotifFilter(val label: String) {
    ALL("Semua"), LOAN("Peminjaman"), SYSTEM("Sistem"), MARK_ALL("Baca Semua")
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onBack: () -> Unit = {},
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf(NotifFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    // Bottom sheet state
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var selectedNotif by remember { mutableStateOf<NotificationUi?>(null) }
    var showSheet by remember { mutableStateOf(false) }

    val displayedNotifs = remember(selectedFilter, searchQuery, uiState.notifications) {
        val filtered = when (selectedFilter) {
            NotifFilter.ALL -> uiState.notifications
            NotifFilter.LOAN -> uiState.notifications.filter { it.type.label == "Peminjaman" }
            NotifFilter.SYSTEM -> uiState.notifications.filter { it.type == NotifType.SYSTEM }
            NotifFilter.MARK_ALL -> uiState.notifications
        }
        if (searchQuery.isBlank()) filtered
        else filtered.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.itemName.contains(searchQuery, ignoreCase = true)
        }
    }

    val grouped = remember(displayedNotifs) {
        displayedNotifs.groupBy { notif ->
            val cal = Calendar.getInstance().apply { timeInMillis = notif.createdAt }
            val today = Calendar.getInstance()
            val yest = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            when {
                isSameDay(cal, today) -> "Hari Ini"
                isSameDay(cal, yest) -> "Kemarin"
                else -> SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id"))
                    .format(Date(notif.createdAt))
                    .replaceFirstChar { it.uppercase() }
            }
        }.entries.toList()
    }

    val allCount = uiState.notifications.size
    val loanCount = uiState.notifications.count { it.type.label == "Peminjaman" }
    val sysCount = uiState.notifications.count { it.type == NotifType.SYSTEM }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Notifikasi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, "Kembali",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: date filter */ }) {
                        Icon(
                            Icons.Outlined.CalendarMonth, "Filter tanggal",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                placeholder = {
                    Text("Search...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                )
            )

            // Filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                item {
                    FilterChipItem(
                        "Semua", allCount,
                        selectedFilter == NotifFilter.ALL
                    ) { selectedFilter = NotifFilter.ALL }
                }
                item {
                    FilterChipItem(
                        "Peminjaman", loanCount,
                        selectedFilter == NotifFilter.LOAN
                    ) { selectedFilter = NotifFilter.LOAN }
                }
                item {
                    FilterChipItem(
                        "Sistem", sysCount,
                        selectedFilter == NotifFilter.SYSTEM
                    ) { selectedFilter = NotifFilter.SYSTEM }
                }
                item {
                    val hasUnread = uiState.notifications.any { !it.isRead }
                    Surface(
                        onClick = { viewModel.markAllRead(); selectedFilter = NotifFilter.ALL },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        enabled = hasUnread
                    ) {
                        Text(
                            text = "Baca Semua",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (hasUnread) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // List content
            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Black80)
                }
            } else if (grouped.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.NotificationsNone, null,
                            modifier = Modifier.size(52.dp),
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
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    grouped.forEach { (dateLabel, notifs) ->
                        item(key = "header_$dateLabel") {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                        items(notifs, key = { it.id }) { notif ->
                            NotifItem(
                                notif = notif,
                                onClick = {
                                    selectedNotif = notif
                                    showSheet = true
                                    viewModel.markRead(notif.id)
                                }
                            )
                        }
                        item(key = "spacer_$dateLabel") {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }

    if (showSheet && selectedNotif != null) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false; selectedNotif = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 8.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        ) {
            NotifDetailSheet(
                notif = selectedNotif!!,
                onDismiss = { showSheet = false; selectedNotif = null }
            )
        }
    }
}


@Composable
private fun NotifDetailSheet(
    notif: NotificationUi,
    onDismiss: () -> Unit
) {
    val relativeTime = remember(notif.createdAt) { formatRelativeTime(notif.createdAt) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(16.dp),
                color = notif.type.iconBackground
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = notif.type.icon,
                        contentDescription = null,
                        tint = notif.type.iconTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = notif.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = relativeTime,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Text(
            text = buildAnnotatedString {
                append(notif.bodyPrefix)
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    append(notif.itemName)
                }
                val fullSuffix = notif.bodyFull
                    .removePrefix(notif.bodyPrefix)
                    .removePrefix(notif.itemName)
                append(fullSuffix)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Black80,
                contentColor = White
            )
        ) {
            Text(
                text = "Tutup",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}


@Composable
private fun FilterChipItem(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) Black80 else MaterialTheme.colorScheme.surface,
        border = if (!selected) BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) White else MaterialTheme.colorScheme.onSurface
            )
            if (count > 0) {
                Surface(shape = CircleShape, color = if (selected) White else Black80) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Black80 else White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun NotifItem(
    notif: NotificationUi,
    onClick: () -> Unit
) {
    val relativeTime = remember(notif.createdAt) { formatRelativeTime(notif.createdAt) }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = notif.type.iconBackground
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = notif.type.icon,
                        contentDescription = null,
                        tint = notif.type.iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = notif.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (!notif.isRead) FontWeight.Bold else FontWeight.Normal,
                    color = if (!notif.isRead) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildAnnotatedString {
                        append(notif.bodyPrefix)
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(notif.itemName)
                        }
                        append(notif.bodySuffix)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (!notif.isRead) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!notif.isRead) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(StatusOverdue)
                    )
                } else {
                    Spacer(modifier = Modifier.size(8.dp))
                }
                Text(
                    text = relativeTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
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