package com.smkn7smg.sijainventory.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smkn7smg.sijainventory.feature.loan.LoanItemUi
import com.smkn7smg.sijainventory.feature.loan.LoanStatus
import com.smkn7smg.sijainventory.feature.loan.sampleLoans
import com.smkn7smg.sijainventory.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// ─── Progress step model ──────────────────────────────────────────────────────

enum class StepState {
    DONE,
    ACTIVE,
    REJECTED,
    PENDING
}

data class LoanProgressStep(
    val label: String,
    val timestamp: Long?,
    val state: StepState,
    val note: String? = null
)

// ─── Extended loan detail model ───────────────────────────────────────────────

data class LoanDetailUi(
    val loan: LoanItemUi,
    val borrowerName: String,
    val borrowerClass: String,
    val loanType: String,
    val rejectionReason: String?,
    val steps: List<LoanProgressStep>
)

// ─── Sample data ──────────────────────────────────────────────────────────────

private val dateFmt = SimpleDateFormat("d MMMM yyyy, HH:mm", Locale("id"))
private fun ts(offset: Long) = System.currentTimeMillis() - offset

val sampleLoanDetails = mapOf(
    "2" to LoanDetailUi(
        loan          = sampleLoans.first { it.id == "2" },
        borrowerName  = "Atha Reruto Satria Dianjati",
        borrowerClass = "13 SIJA 2",
        loanType      = "Dijadwalkan",
        rejectionReason = null,
        steps = listOf(
            LoanProgressStep("Menunggu Persetujuan", ts(5*3600_000 + 2*60_000), StepState.DONE),
            LoanProgressStep("Siap Diambil",         ts(5*3600_000 - 10*60_000), StepState.DONE),
            LoanProgressStep("Alat Digunakan",       ts(5*3600_000 - 10*60_000), StepState.DONE),
            LoanProgressStep("Verifikasi Pengembalian", ts(3*3600_000), StepState.DONE),
            LoanProgressStep("Peminjaman Selesai",   ts(3*3600_000), StepState.DONE),
        )
    ),
    // OVERDUE — ditolak di step ke-2
    "3" to LoanDetailUi(
        loan          = sampleLoans.first { it.id == "3" },
        borrowerName  = "Atha Reruto Satria Dianjati",
        borrowerClass = "13 SIJA 2",
        loanType      = "Dijadwalkan",
        rejectionReason = "Stok Stripper FO sedang kosong karena digunakan untuk ujian kelas XII SIJA 1.",
        steps = listOf(
            LoanProgressStep("Menunggu Persetujuan", ts(7*3600_000 + 2*60_000), StepState.DONE),
            LoanProgressStep("Siap Diambil",         ts(7*3600_000), StepState.REJECTED, "(Ditolak)"),
            LoanProgressStep("Alat Digunakan",       null, StepState.PENDING),
            LoanProgressStep("Verifikasi Pengembalian", null, StepState.PENDING),
            LoanProgressStep("Peminjaman Selesai",   null, StepState.PENDING),
        )
    ),
    // PENDING — sedang berjalan, step ke-2 ACTIVE
    "4" to LoanDetailUi(
        loan          = sampleLoans.first { it.id == "4" },
        borrowerName  = "Atha Reruto Satria Dianjati",
        borrowerClass = "13 SIJA 2",
        loanType      = "Dijadwalkan",
        rejectionReason = null,
        steps = listOf(
            LoanProgressStep("Menunggu Persetujuan", ts(24*3600_000 + 2*60_000), StepState.DONE),
            LoanProgressStep("Siap Diambil",         ts(24*3600_000 - 10*60_000), StepState.ACTIVE),
            LoanProgressStep("Alat Digunakan",       null, StepState.PENDING),
            LoanProgressStep("Verifikasi Pengembalian", null, StepState.PENDING),
            LoanProgressStep("Peminjaman Selesai",   null, StepState.PENDING),
        )
    ),
    // ACTIVE — sedang digunakan
    "1" to LoanDetailUi(
        loan          = sampleLoans.first { it.id == "1" },
        borrowerName  = "Atha Reruto Satria Dianjati",
        borrowerClass = "13 SIJA 2",
        loanType      = "Dijadwalkan",
        rejectionReason = null,
        steps = listOf(
            LoanProgressStep("Menunggu Persetujuan", ts(2*24*3600_000 + 2*60_000), StepState.DONE),
            LoanProgressStep("Siap Diambil",         ts(2*24*3600_000 - 10*60_000), StepState.DONE),
            LoanProgressStep("Alat Digunakan",       ts(2*24*3600_000 - 20*60_000), StepState.ACTIVE),
            LoanProgressStep("Verifikasi Pengembalian", null, StepState.PENDING),
            LoanProgressStep("Peminjaman Selesai",   null, StepState.PENDING),
        )
    ),
)

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanDetailScreen(
    loanId: String,
    onBackClick: () -> Unit = {},
    onHelpClick: () -> Unit = {},
    onBorrowAgain: () -> Unit = {},
    onReapply: () -> Unit = {},
    onScanQR: () -> Unit = {},
    viewModel: LoanDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(loanId) { viewModel.load(loanId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detail Peminjaman",
                        style      = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali",
                            tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                actions = {
                    IconButton(onClick = onHelpClick) {
                        Icon(Icons.Outlined.HelpOutline, "Bantuan",
                            tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            uiState.detail?.let { detail ->
                BottomActionBar(
                    status       = detail.loan.status,
                    onBorrowAgain = onBorrowAgain,
                    onReapply    = onReapply,
                    onScanQR     = onScanQR
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), Alignment.Center) {
                    CircularProgressIndicator(color = Black80)
                }
            }
            uiState.error != null -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(uiState.error ?: "Tidak ditemukan",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { viewModel.load(loanId) }) { Text("Coba lagi") }
                    }
                }
            }
            uiState.detail != null -> {
                LoanDetailContent(
                    detail    = uiState.detail!!,
                    modifier  = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

// ─── Main content ─────────────────────────────────────────────────────────────

@Composable
private fun LoanDetailContent(
    detail: LoanDetailUi,
    modifier: Modifier = Modifier
) {
    val loan   = detail.loan
    val status = loan.status

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ── Status hero ──────────────────────────────────────────────────────
        Spacer(Modifier.height(24.dp))
        StatusHero(status = status)
        Spacer(Modifier.height(28.dp))

        // ── Banner alasan penolakan (hanya OVERDUE/ditolak) ──────────────────
        if (status == LoanStatus.OVERDUE && detail.rejectionReason != null) {
            RejectionBanner(reason = detail.rejectionReason)
            Spacer(Modifier.height(16.dp))
        }

        // ── Rincian Barang ───────────────────────────────────────────────────
        DetailSection(title = "Rincian Barang") {
            ItemDetailRow(loan = loan)
        }

        Spacer(Modifier.height(12.dp))

        // ── Data Peminjam ────────────────────────────────────────────────────
        DetailSection(title = "Data Peminjam") {
            DataRow("Nama Lengkap",       detail.borrowerName)
            DataRow("Kelas",              detail.borrowerClass)
            DataRow("Tipe Peminjaman",    detail.loanType)
            DataRow("Durasi Peminjaman",  loan.duration)
        }

        Spacer(Modifier.height(12.dp))

        // ── Progres Peminjaman ───────────────────────────────────────────────
        DetailSection(title = "Progres Peminjaman") {
            LoanProgressTimeline(steps = detail.steps)
        }

        Spacer(Modifier.height(8.dp))
    }
}

// ─── Status hero ──────────────────────────────────────────────────────────────

@Composable
private fun StatusHero(status: LoanStatus) {
    val (bgColor, iconTint, icon, title, subtitle) = when (status) {
        LoanStatus.RETURNED -> HeroStyle(
            bg       = StatusAvailableContainer,
            tint     = StatusAvailable,
            icon     = Icons.Outlined.CheckCircle,
            title    = "Peminjaman Selesai",
            subtitle = "Alat telah dikembalikan dalam kondisi baik. Terima kasih sudah menjaga inventaris Lab!"
        )
        LoanStatus.OVERDUE -> HeroStyle(
            bg       = StatusOverdueContainer,
            tint     = StatusOverdue,
            icon     = Icons.Outlined.Cancel,
            title    = "Pengajuan Ditolak",
            subtitle = "Maaf, permintaanmu tidak disetujui. Silakan cek alasan penolakan di bawah ini."
        )
        LoanStatus.PENDING -> HeroStyle(
            bg       = StatusPendingContainer,
            tint     = StatusPending,
            icon     = Icons.Outlined.HourglassEmpty,
            title    = "Permintaan Dikirim",
            subtitle = "Silakan ambil alat di Lab dan scan QR Code pada barang yang dipinjam."
        )
        LoanStatus.ACTIVE -> HeroStyle(
            bg       = StatusAvailableContainer,
            tint     = StatusAvailable,
            icon     = Icons.Outlined.Inventory2,
            title    = "Sedang Dipinjam",
            subtitle = "Alat sedang kamu gunakan. Kembalikan tepat waktu ya!"
        )
    }

    // Icon bulat besar
    Surface(
        modifier = Modifier.size(72.dp),
        shape    = RoundedCornerShape(20.dp),
        color    = bgColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(36.dp), tint = iconTint)
        }
    }
    Spacer(Modifier.height(14.dp))
    Text(
        text       = title,
        style      = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color      = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text       = subtitle,
        style      = MaterialTheme.typography.bodyMedium,
        color      = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign  = TextAlign.Center,
        lineHeight = 21.sp,
        modifier   = Modifier.padding(horizontal = 32.dp)
    )
}

private data class HeroStyle(
    val bg: Color, val tint: Color, val icon: ImageVector,
    val title: String, val subtitle: String
)
private operator fun HeroStyle.component1() = bg
private operator fun HeroStyle.component2() = tint
private operator fun HeroStyle.component3() = icon
private operator fun HeroStyle.component4() = title
private operator fun HeroStyle.component5() = subtitle

// ─── Rejection banner ─────────────────────────────────────────────────────────

@Composable
private fun RejectionBanner(reason: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape  = RoundedCornerShape(14.dp),
        color  = StatusOverdueContainer,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, StatusOverdue.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Warning, null,
                    Modifier.size(18.dp), tint = StatusOverdue)
                Text(
                    "Alasan Penolakan",
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color      = StatusOverdue
                )
            }
            Text(
                text  = reason,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 21.sp
            )
        }
    }
}

// ─── Section wrapper ──────────────────────────────────────────────────────────

@Composable
private fun DetailSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape  = RoundedCornerShape(16.dp),
        color  = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            0.5.dp, MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Section title dengan divider dashed-style
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text       = title,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onSurface
                )
                // Garis divider di kanan judul
                HorizontalDivider(
                    modifier  = Modifier.weight(1f),
                    thickness = 0.5.dp,
                    color     = MaterialTheme.colorScheme.outlineVariant
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                content = content
            )
        }
    }
}

// ─── Item detail row ──────────────────────────────────────────────────────────

@Composable
private fun ItemDetailRow(loan: LoanItemUi) {
    val timeFmt = SimpleDateFormat("HH:mm", Locale("id"))
    val timeStr = timeFmt.format(Date(loan.borrowDate))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Foto + nama + waktu + qty
        Row(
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
                        Icon(Icons.Outlined.Inventory2, null,
                            Modifier.size(22.dp), tint = Gray50)
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(loan.itemName,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color      = MaterialTheme.colorScheme.onSurface)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(timeStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("·", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline)
                    Text(loan.duration,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("${loan.quantity}x",
                style      = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color      = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

        // Alasan
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment     = Alignment.Top
        ) {
            Icon(Icons.Outlined.Description, null,
                Modifier.size(16.dp).padding(top = 2.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Alasan Peminjaman",
                    style      = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color      = MaterialTheme.colorScheme.onSurface)
                Text(loan.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ─── Data row (label kiri, nilai kanan) ──────────────────────────────────────

@Composable
private fun DataRow(label: String, value: String) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value,
            style      = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color      = MaterialTheme.colorScheme.onSurface)
    }
}

// ─── Progress timeline ────────────────────────────────────────────────────────

@Composable
private fun LoanProgressTimeline(steps: List<LoanProgressStep>) {
    val dateFmt = SimpleDateFormat("d MMMM yyyy, HH:mm", Locale("id"))

    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        steps.forEachIndexed { index, step ->
            val isLast = index == steps.lastIndex

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment     = Alignment.Top
            ) {
                // ── Icon + connector line ────────────────────────────────────
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier            = Modifier.width(28.dp)
                ) {
                    StepIcon(state = step.state)

                    // Connector line ke step berikutnya
                    if (!isLast) {
                        val lineColor = when {
                            step.state == StepState.DONE &&
                                    steps[index + 1].state == StepState.DONE    -> StatusAvailable
                            step.state == StepState.DONE &&
                                    steps[index + 1].state == StepState.ACTIVE  -> AccentBlue
                            step.state == StepState.DONE &&
                                    steps[index + 1].state == StepState.REJECTED -> StatusOverdue
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(lineColor)
                        )
                    }
                }

                // ── Label + timestamp ────────────────────────────────────────
                Column(
                    modifier            = Modifier.padding(top = 4.dp, bottom = if (isLast) 0.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text       = step.label,
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = if (step.state != StepState.PENDING) FontWeight.SemiBold
                        else FontWeight.Normal,
                        color      = if (step.state != StepState.PENDING)
                            MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val timeText = if (step.timestamp != null) {
                        dateFmt.format(Date(step.timestamp)) +
                                (step.note?.let { " $it" } ?: "") + " WIB"
                    } else {
                        "-- : -- WIB"
                    }
                    Text(
                        text  = timeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StepIcon(state: StepState) {
    val backgroundColor = when (state) {
        StepState.DONE     -> StatusAvailable
        StepState.ACTIVE   -> AccentBlue
        StepState.REJECTED -> StatusOverdue
        StepState.PENDING  -> MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            StepState.DONE     -> Icon(Icons.Outlined.Check, null, Modifier.size(14.dp), tint = Color.White)
            StepState.ACTIVE   -> CircularProgressIndicator(Modifier.size(12.dp), Color.White, 1.5.dp)
            StepState.REJECTED -> Icon(Icons.Outlined.Close, null, Modifier.size(14.dp), tint = Color.White)
            StepState.PENDING  -> Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f)))
        }
    }
}


@Composable
private fun BottomActionBar(
    status: LoanStatus,
    onBorrowAgain: () -> Unit,
    onReapply: () -> Unit,
    onScanQR: () -> Unit
) {
    Surface(
        modifier      = Modifier.fillMaxWidth(),
        color         = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            when (status) {
                LoanStatus.RETURNED -> {
                    // Outline button "Pinjam Lagi"
                    OutlinedButton(
                        onClick  = onBorrowAgain,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape    = RoundedCornerShape(14.dp),
                        border   = androidx.compose.foundation.BorderStroke(
                            1.dp, MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Text("Pinjam Lagi",
                            style      = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color      = MaterialTheme.colorScheme.onSurface)
                    }
                }
                LoanStatus.OVERDUE -> {
                    // Outline button "Ajukan Ulang"
                    OutlinedButton(
                        onClick  = onReapply,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape    = RoundedCornerShape(14.dp),
                        border   = androidx.compose.foundation.BorderStroke(
                            1.dp, MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Text("Ajukan Ulang",
                            style      = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color      = MaterialTheme.colorScheme.onSurface)
                    }
                }
                LoanStatus.PENDING, LoanStatus.ACTIVE -> {
                    // Solid hitam "Scan QR Pengambilan"
                    Button(
                        onClick  = onScanQR,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape    = RoundedCornerShape(14.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = Black80,
                            contentColor   = White
                        )
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Scan QR Pengambilan",
                            style      = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}