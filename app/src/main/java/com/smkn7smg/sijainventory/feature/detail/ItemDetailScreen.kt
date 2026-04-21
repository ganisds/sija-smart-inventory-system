package com.smkn7smg.sijainventory.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smkn7smg.sijainventory.feature.home.InventoryItemUi
import com.smkn7smg.sijainventory.feature.home.ItemStatusUi
import com.smkn7smg.sijainventory.ui.theme.*


data class InventoryItemDetail(
    val item: InventoryItemUi,
    val totalStock: Int,
    val availableStock: Int,
    val description: String,
    val usageSteps: List<UsageStep>
)

data class UsageStep(
    val number: Int,
    val title: String,
    val body: String
)


val sampleItemDetails = mapOf(
    "1" to InventoryItemDetail(
        item = com.smkn7smg.sijainventory.feature.home.sampleItems.first { it.id == "1" },
        totalStock = 2,
        availableStock = 1,
        description = "Alat presisi yang dirancang khusus untuk mengupas lapisan buffer atau coating pada kabel serat optik tanpa merusak inti kacanya (core). Memiliki dua lubang pengupas yang telah dikalibrasi pabrik untuk memastikan akurasi tinggi saat proses terminasi kabel.",
        usageSteps = listOf(
            UsageStep(1, "Pilih Lubang yang Sesuai", "Gunakan lubang besar untuk mengupas jaket luar kabel (2-3 mm) dan lubang kecil untuk mengupas lapisan buffer (250 mikron)."),
            UsageStep(2, "Posisikan Kabel", "Masukkan ujung kabel fiber optik ke dalam celah pisau sesuai panjang yang dibutuhkan."),
            UsageStep(3, "Tekan & Tarik", "Tekan gagang stripper dengan mantap, lalu tarik kabel ke arah luar secara perlahan dan tegak lurus."),
            UsageStep(4, "Bersihkan Core", "Setelah terkupas, bersihkan sisa lapisan pada core menggunakan tisu alkohol sebelum melakukan proses cleaving."),
        )
    ),
    "2" to InventoryItemDetail(
        item = com.smkn7smg.sijainventory.feature.home.sampleItems.first { it.id == "2" },
        totalStock = 10,
        availableStock = 8,
        description = "Router MikroTik RB951 dengan 5 port ethernet PoE dan wireless 2.4GHz. Cocok untuk jaringan skala kecil hingga menengah di lingkungan lab.",
        usageSteps = listOf(
            UsageStep(1, "Hubungkan Power", "Gunakan adaptor 24V PoE yang disertakan atau injeksi PoE melalui port 1."),
            UsageStep(2, "Akses via WinBox", "Download WinBox di PC, scan neighbor, lalu login dengan user admin dan password kosong."),
            UsageStep(3, "Konfigurasi Interface", "Atur IP address pada interface ether1 sebagai WAN dan ether2-5 sebagai LAN bridge."),
        )
    ),
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    itemId: String,
    onBackClick: () -> Unit = {},
    onBorrowClick: (String) -> Unit = {},
    onHelpClick: () -> Unit = {},
    viewModel: ItemDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(itemId) { viewModel.load(itemId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Barang",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onHelpClick) {
                        Icon(
                            Icons.Outlined.HelpOutline,
                            contentDescription = "Bantuan",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            uiState.detail?.let { detail ->
                BottomBorrowBar(
                    item = detail.item,
                    onBorrowClick = { onBorrowClick(itemId) }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Black80) }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.error ?: "Barang tidak ditemukan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { viewModel.load(itemId) }) {
                            Text("Coba lagi")
                        }
                    }
                }
            }

            uiState.detail != null -> {
                DetailContent(
                    detail = uiState.detail!!,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}


@Composable
private fun DetailContent(
    detail: InventoryItemDetail,
    modifier: Modifier = Modifier
) {
    val item = detail.item

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .height(260.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            if (item.imageUrl != null) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Gray50
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    lineHeight = 30.sp
                )
                StatusBadge(status = item.status)
            }

            Text(
                text = "Tersedia ${detail.availableStock} dari ${detail.totalStock} unit",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (item.tags.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.tags.forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Deskripsi Barang",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
        }

        if (detail.usageSteps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(28.dp))
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Cara Penggunaan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                detail.usageSteps.forEach { step ->
                    UsageStepRow(step = step)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}


@Composable
private fun StatusBadge(status: ItemStatusUi) {
    val (bgColor, textColor, label) = when (status) {
        ItemStatusUi.AVAILABLE   -> Triple(StatusAvailableContainer, StatusAvailable, "Tersedia")
        ItemStatusUi.BORROWED    -> Triple(StatusBorrowedContainer,  StatusBorrowed,  "Dipinjam")
        ItemStatusUi.UNAVAILABLE -> Triple(StatusOverdueContainer,   StatusOverdue,   "Tidak Tersedia")
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}


@Composable
private fun UsageStepRow(step: UsageStep) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "${step.number}.",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(20.dp)
        )
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface)) {
                    append("${step.title}: ")
                }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                    append(step.body)
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp
        )
    }
}


@Composable
private fun BottomBorrowBar(
    item: InventoryItemUi,
    onBorrowClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Button(
            onClick = onBorrowClick,
            enabled = item.status == ItemStatusUi.AVAILABLE,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Black80,
                contentColor = White,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Text(
                text = when (item.status) {
                    ItemStatusUi.AVAILABLE   -> "Pinjam Barang"
                    ItemStatusUi.BORROWED    -> "Sedang Dipinjam"
                    ItemStatusUi.UNAVAILABLE -> "Tidak Tersedia"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}