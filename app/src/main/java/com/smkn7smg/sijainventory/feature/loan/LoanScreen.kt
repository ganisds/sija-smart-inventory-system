package com.smkn7smg.sijainventory.feature.loan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smkn7smg.sijainventory.feature.navigation.Screen
import com.smkn7smg.sijainventory.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*


enum class LoanStatus(val label: String, val color: Color) {
    ACTIVE("Dipinjam", StatusAvailable),
    PENDING("Menunggu", StatusPending),
    RETURNED("Dikembalikan", StatusAvailable.copy(alpha = 0.7f)),
    OVERDUE("Terlambat", StatusOverdue)
}

data class LoanItemUi(
    val id: String,
    val itemId: String,
    val itemName: String,
    val itemImageUrl: String? = null,
    val quantity: Int,
    val borrowDate: Long,
    val duration: String,
    val durationMinutes: Int,
    val returnDate: Long? = null,
    val status: LoanStatus,
    val reason: String,
    val teacherName: String? = null,
    val notes: String? = null
)

val sampleLoans = listOf(
    LoanItemUi(
        id = "1",
        itemId = "1",
        itemName = "Stripper Fiber Optik",
        quantity = 1,
        borrowDate = System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1000,
        duration = "2 Jam 15 Menit",
        durationMinutes = 135,
        returnDate = null,
        status = LoanStatus.ACTIVE,
        reason = "Untuk praktik",
        teacherName = "Bpk. Ahmad"
    ),
    LoanItemUi(
        id = "2",
        itemId = "2",
        itemName = "MikroTik RouterBoard RB951",
        quantity = 2,
        borrowDate = System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000,
        duration = "3 Jam",
        durationMinutes = 180,
        returnDate = System.currentTimeMillis() - 3 * 24 * 60 * 60 * 1000,
        status = LoanStatus.RETURNED,
        reason = "Butuh untuk presentasi",
        teacherName = "Bpk. Budi"
    ),
    LoanItemUi(
        id = "3",
        itemId = "5",
        itemName = "ESP32 Development Board",
        quantity = 1,
        borrowDate = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000,
        duration = "45 Menit",
        durationMinutes = 45,
        returnDate = null,
        status = LoanStatus.OVERDUE,
        reason = "Ingin buat tugas jurusan",
        teacherName = "Ibu Citra"
    ),
    LoanItemUi(
        id = "4",
        itemId = "3",
        itemName = "Fusion Splicer Fujikura 80S",
        quantity = 1,
        borrowDate = System.currentTimeMillis() - 1 * 24 * 60 * 60 * 1000,
        duration = "1 Jam 30 Menit",
        durationMinutes = 90,
        returnDate = null,
        status = LoanStatus.PENDING,
        reason = "Untuk praktik fiber optic",
        teacherName = null
    )
)


private enum class LoanTabFilter(val label: String) {
    ACTIVE("Aktif"),
    DONE("Selesai"),
    REJECTED("Ditolak")
}

private enum class DateRangeFilter(val label: String) {
    DAILY("Harian"),
    WEEKLY("Mingguan")
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanScreen(
    onBackPressed: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onExtendLoan: (String) -> Unit = {},
    onReturnLoan: (String) -> Unit = {},
    onBrowseClick: () -> Unit = {},
    onSeeDetail: (String) -> Unit = {},
    viewModel: LoanViewModel = hiltViewModel()
) {
    val uiState          by viewModel.uiState.collectAsState()
    var selectedTab      by remember { mutableStateOf(LoanTabFilter.ACTIVE) }
    var dateRangeFilter  by remember { mutableStateOf(DateRangeFilter.DAILY) }
    var selectedLoan     by remember { mutableStateOf<LoanItemUi?>(null) }
    var showSheet        by remember { mutableStateOf(false) }

    val filteredLoans = remember(selectedTab, uiState.loans) {
        when (selectedTab) {
            LoanTabFilter.ACTIVE   -> uiState.loans.filter {
                it.status == LoanStatus.ACTIVE || it.status == LoanStatus.PENDING
            }
            LoanTabFilter.DONE     -> uiState.loans.filter { it.status == LoanStatus.RETURNED }
            LoanTabFilter.REJECTED -> uiState.loans.filter { it.status == LoanStatus.OVERDUE }
        }
    }

    val grouped = remember(filteredLoans) {
        filteredLoans.groupBy { loan ->
            val cal   = Calendar.getInstance().apply { timeInMillis = loan.borrowDate }
            val today = Calendar.getInstance()
            val yest  = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            when {
                isSameDay(cal, today) -> "Hari Ini"
                isSameDay(cal, yest)  -> "Kemarin"
                else -> SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id"))
                    .format(Date(loan.borrowDate))
                    .replaceFirstChar { it.uppercase() }
            }
        }.entries.toList()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            DarkLoanHeader()

            LoanTabSelector(
                selectedTab   = selectedTab,
                onTabSelected = { selectedTab = it },
                modifier      = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            )


            if (selectedTab != LoanTabFilter.ACTIVE) {
                DateRangeBar(
                    selected  = dateRangeFilter,
                    onSelect  = { dateRangeFilter = it },
                    modifier  = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Black80)
                }
            } else if (filteredLoans.isEmpty()) {
                LoanEmptyState(
                    tab           = selectedTab,
                    onBrowseClick = onBrowseClick,
                    modifier      = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier        = Modifier.fillMaxSize(),
                    contentPadding  = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    grouped.forEach { (dateLabel, loans) ->
                        item(key = "header_$dateLabel") {
                            Text(
                                text     = dateLabel,
                                style    = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color    = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
                            )
                        }
                        items(loans, key = { it.id }) { loan ->
                            LoanItemCard(
                                loan        = loan,
                                onClick     = { selectedLoan = loan; showSheet = true },
                                onExtend    = { onExtendLoan(loan.id) },
                                onReturn    = { onReturnLoan(loan.id) },
                                onSeeDetail = { onSeeDetail(loan.id) }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showSheet && selectedLoan != null) {
        LoanDetailSheet(
            loan      = selectedLoan!!,
            onDismiss = { showSheet = false; selectedLoan = null },
            onExtend  = { onExtendLoan(selectedLoan!!.id); showSheet = false },
            onReturn  = { onReturnLoan(selectedLoan!!.id); showSheet = false }
        )
    }
}


@Composable
private fun DarkLoanHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Black100)
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 56.dp, bottom = 42.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text  = "Pinjamanku",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 36.sp
                ),
                color = White
            )
            Text(
                text       = "Pantau alat yang sedang kamu bawa hari ini.",
                style      = MaterialTheme.typography.bodyLarge,
                color      = White.copy(alpha = 0.65f),
                lineHeight = 24.sp
            )
        }
    }
}


@Composable
private fun LoanTabSelector(
    selectedTab: LoanTabFilter,
    onTabSelected: (LoanTabFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        color    = MaterialTheme.colorScheme.surfaceContainerLow,
        border   = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LoanTabFilter.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                Surface(
                    onClick         = { onTabSelected(tab) },
                    modifier        = Modifier.weight(1f),
                    shape           = RoundedCornerShape(12.dp),
                    color           = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shadowElevation = if (isSelected) 2.dp else 0.dp
                ) {
                    Text(
                        text       = tab.label,
                        style      = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color      = if (isSelected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign  = TextAlign.Center,
                        modifier   = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun DateRangeBar(
    selected: DateRangeFilter,
    onSelect: (DateRangeFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier              = modifier.fillMaxWidth(),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DateRangeFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Surface(
                onClick = { onSelect(filter) },
                shape   = CircleShape,
                color   = if (isSelected) Black80 else MaterialTheme.colorScheme.surface,
                border  = if (!isSelected)
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                else null
            ) {
                Text(
                    text       = filter.label,
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color      = if (isSelected) White else MaterialTheme.colorScheme.onSurface,
                    modifier   = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            onClick = { /* TODO: date picker */ },
            shape   = RoundedCornerShape(10.dp),
            color   = MaterialTheme.colorScheme.surface,
            border  = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Icon(
                Icons.Outlined.CalendarMonth,
                contentDescription = "Pilih tanggal",
                tint     = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(8.dp).size(20.dp)
            )
        }
    }
}


@Composable
fun LoanItemCard(
    loan: LoanItemUi,
    onClick: () -> Unit,
    onExtend: () -> Unit,
    onReturn: () -> Unit,
    onSeeDetail: () -> Unit = {}
) {
    val timeFmt = SimpleDateFormat("HH:mm", Locale("id"))
    val timeStr = timeFmt.format(Date(loan.borrowDate))

    val (headerBg, headerIcon, headerIconTint, headerTitle, headerSubtitle) = when (loan.status) {
        LoanStatus.ACTIVE  -> CardHeaderStyle(
            bg       = StatusAvailableContainer,
            iconTint = StatusAvailable,
            icon     = Icons.Outlined.CheckCircle,
            title    = "Peminjaman Aktif",
            subtitle = "Sedang kamu bawa sekarang."
        )
        LoanStatus.PENDING -> CardHeaderStyle(
            bg       = StatusPendingContainer,
            iconTint = StatusPending,
            icon     = Icons.Outlined.HourglassEmpty,
            title    = "Menunggu Persetujuan",
            subtitle = "Menunggu konfirmasi dari guru."
        )
        LoanStatus.RETURNED -> CardHeaderStyle(
            bg       = StatusAvailableContainer,
            iconTint = StatusAvailable,
            icon     = Icons.Outlined.CheckCircle,
            title    = "Peminjaman Selesai",
            subtitle = "Alat telah dikembalikan dalam kondisi baik."
        )
        LoanStatus.OVERDUE -> CardHeaderStyle(
            bg       = StatusOverdueContainer,
            iconTint = StatusOverdue,
            icon     = Icons.Outlined.Warning,
            title    = "Peminjaman Terlambat",
            subtitle = "Segera kembalikan alat ke lab."
        )
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector        = headerIcon,
                    contentDescription = null,
                    tint               = headerIconTint,
                    modifier           = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text       = headerTitle,
                        style      = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color      = headerIconTint
                    )
                    Text(
                        text  = headerSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = headerIconTint.copy(alpha = 0.75f)
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color     = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape    = RoundedCornerShape(10.dp),
                    color    = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    if (loan.itemImageUrl != null) {
                        AsyncImage(
                            model              = loan.itemImageUrl,
                            contentDescription = loan.itemName,
                            contentScale       = ContentScale.Crop,
                            modifier           = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint               = Gray50,
                                modifier           = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text       = loan.itemName,
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color      = MaterialTheme.colorScheme.onSurface,
                        maxLines   = 1,
                        overflow   = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            text  = timeStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("·",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline)
                        Text(
                            text  = loan.duration,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text       = "${loan.quantity}x",
                    style      = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color      = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                modifier  = Modifier.padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color     = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Description,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier           = Modifier.size(16.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text       = "Alasan Peminjaman",
                        style      = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text     = loan.reason,
                        style    = MaterialTheme.typography.bodySmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (loan.status == LoanStatus.ACTIVE) {
                HorizontalDivider(
                    modifier  = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color     = MaterialTheme.colorScheme.outlineVariant
                )
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick  = onExtend,
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(10.dp),
                        border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Icon(Icons.Outlined.Update, null, Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Perpanjang", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick  = onReturn,
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(10.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = Black80,
                            contentColor   = White
                        )
                    ) {
                        Icon(Icons.Outlined.AssignmentReturn, null, Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Kembalikan", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color     = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeeDetail() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = "Lihat Detail Peminjaman",
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Normal,
                    color      = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier           = Modifier.size(20.dp)
                )
            }
        }
    }
}


private data class CardHeaderStyle(
    val bg: Color,
    val icon: ImageVector,
    val iconTint: Color,
    val title: String,
    val subtitle: String
)

private operator fun CardHeaderStyle.component1() = bg
private operator fun CardHeaderStyle.component2() = icon
private operator fun CardHeaderStyle.component3() = iconTint
private operator fun CardHeaderStyle.component4() = title
private operator fun CardHeaderStyle.component5() = subtitle

@Composable
private fun headerIconTint(status: LoanStatus): Color = when (status) {
    LoanStatus.ACTIVE   -> StatusAvailable
    LoanStatus.PENDING  -> StatusPending
    LoanStatus.RETURNED -> StatusAvailable
    LoanStatus.OVERDUE  -> StatusOverdue
}


@Composable
private fun LoanEmptyState(
    tab: LoanTabFilter,
    onBrowseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (title, subtitle) = when (tab) {
        LoanTabFilter.ACTIVE   ->
            "Tidak Ada Peminjaman Aktif" to
                    "Sepertinya kamu sedang tidak meminjam alat\napa pun. Ingin mulai meminjam untuk praktik?"
        LoanTabFilter.DONE     ->
            "Belum Ada Riwayat Selesai" to
                    "Peminjaman yang sudah dikembalikan\nakan muncul di sini."
        LoanTabFilter.REJECTED ->
            "Tidak Ada Peminjaman Ditolak" to
                    "Pengajuan yang ditolak oleh guru\nakan muncul di sini."
    }

    Column(
        modifier              = modifier.fillMaxWidth(),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
            Icon(
                Icons.Outlined.Inventory,
                contentDescription = null,
                modifier           = Modifier.size(120.dp),
                tint               = MaterialTheme.colorScheme.outlineVariant
            )
        }
        Spacer(Modifier.height(28.dp))
        Text(
            text       = title,
            style      = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color      = MaterialTheme.colorScheme.onSurface,
            textAlign  = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text       = subtitle,
            style      = MaterialTheme.typography.bodyMedium,
            color      = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign  = TextAlign.Center,
            lineHeight = 22.sp
        )
        if (tab == LoanTabFilter.ACTIVE) {
            Spacer(Modifier.height(28.dp))
            Button(
                onClick         = onBrowseClick,
                shape           = RoundedCornerShape(14.dp),
                colors          = ButtonDefaults.buttonColors(
                    containerColor = Black80, contentColor = White
                ),
                contentPadding  = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
            ) {
                Text(
                    "Pinjam Alat Sekarang",
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanDetailSheet(
    loan: LoanItemUi,
    onDismiss: () -> Unit,
    onExtend: () -> Unit,
    onReturn: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val dateFmt    = SimpleDateFormat("dd MMMM yyyy", Locale("id"))
    val timeFmt    = SimpleDateFormat("HH:mm", Locale("id"))

    val statusColor = when (loan.status) {
        LoanStatus.ACTIVE    -> StatusAvailable
        LoanStatus.PENDING   -> StatusPending
        LoanStatus.RETURNED  -> Gray60
        LoanStatus.OVERDUE   -> StatusOverdue
    }
    val statusContainerColor = when (loan.status) {
        LoanStatus.ACTIVE    -> StatusAvailableContainer
        LoanStatus.PENDING   -> StatusPendingContainer
        LoanStatus.RETURNED  -> MaterialTheme.colorScheme.surfaceContainerHigh
        LoanStatus.OVERDUE   -> StatusOverdueContainer
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState       = sheetState,
        shape            = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor   = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(40.dp).height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("Detail Peminjaman",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onSurface)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, "Tutup",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            HorizontalDivider(thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(14.dp),
                color    = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier              = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(52.dp),
                        shape    = RoundedCornerShape(12.dp),
                        color    = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Inventory2, null,
                                Modifier.size(26.dp), tint = Gray50)
                        }
                    }
                    Column(
                        modifier            = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(loan.itemName,
                            style      = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold)
                        Text("${loan.quantity} unit",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = statusContainerColor) {
                        Text(loan.status.label,
                            style      = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color      = statusColor,
                            modifier   = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
            }

            SheetDetailRow(Icons.Outlined.CalendarMonth, "Tanggal Pinjam",
                "${dateFmt.format(Date(loan.borrowDate))} · ${timeFmt.format(Date(loan.borrowDate))}")
            SheetDetailRow(Icons.Outlined.Timer, "Durasi", loan.duration)
            SheetDetailRow(Icons.Outlined.Description, "Alasan", loan.reason)
            loan.teacherName?.let { SheetDetailRow(Icons.Outlined.School, "Guru", it) }
            loan.notes?.let { SheetDetailRow(Icons.Outlined.Notes, "Catatan", it) }

            if (loan.status == LoanStatus.ACTIVE) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick  = onExtend,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape    = RoundedCornerShape(12.dp),
                        border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Icon(Icons.Outlined.Update, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Perpanjang", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick  = onReturn,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = Black80, contentColor = White
                        )
                    ) {
                        Icon(Icons.Outlined.AssignmentReturn, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kembalikan", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetDetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment     = Alignment.Top
    ) {
        Icon(icon, null, Modifier.size(18.dp).padding(top = 2.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(
            modifier            = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

private fun isSameDay(a: Calendar, b: Calendar): Boolean =
    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)