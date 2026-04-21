package com.smkn7smg.sijainventory.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smkn7smg.sijainventory.ui.component.DarkHeader
import com.smkn7smg.sijainventory.ui.component.OverlappingHeaderCardWrapper
import com.smkn7smg.sijainventory.ui.component.QuickLoanCard
import com.smkn7smg.sijainventory.ui.theme.Black80
import com.smkn7smg.sijainventory.ui.theme.Gray50
import com.smkn7smg.sijainventory.ui.theme.StatusAvailable
import com.smkn7smg.sijainventory.ui.theme.StatusBorrowed
import com.smkn7smg.sijainventory.ui.theme.StatusOverdue
import com.smkn7smg.sijainventory.ui.theme.StatusPending
import com.smkn7smg.sijainventory.ui.theme.StatusPendingContainer
import com.smkn7smg.sijainventory.ui.theme.White

data class InventoryItemUi(
    val id: String,
    val name: String,
    val description: String,
    val stock: Int,
    val status: ItemStatusUi,
    val category: String,
    val tags: List<String> = emptyList(),
    val imageUrl: String? = null
)

enum class ItemStatusUi(val label: String) {
    AVAILABLE("Tersedia"),
    BORROWED("Dipinjam"),
    UNAVAILABLE("Tidak Tersedia")
}

val sampleItems = listOf(
    InventoryItemUi("1", "Stripper Fiber Optik", "Alat kupas kabel fiber optik presisi tinggi", 1, ItemStatusUi.BORROWED, "Fiber Optic", listOf("Fiber Optik", "Alat")),
    InventoryItemUi("2", "MikroTik RouterBoard RB951", "Router 5-port PoE, wireless 2.4GHz", 8, ItemStatusUi.AVAILABLE, "Networking", listOf("Networking", "Alat")),
    InventoryItemUi("3", "Fusion Splicer Fujikura 80S", "Alat penyambung fiber optik otomatis", 12, ItemStatusUi.AVAILABLE, "Fiber Optic", listOf("Fiber Optik", "Alat")),
    InventoryItemUi("4", "Optical Power Meter (OPM)", "Pengukur daya sinyal optik", 0, ItemStatusUi.UNAVAILABLE, "Fiber Optic", listOf("Fiber Optik", "Alat")),
    InventoryItemUi("5", "ESP32 Development Board", "Modul WiFi+BT dual-core 240MHz", 15, ItemStatusUi.AVAILABLE, "IoT/Micro", listOf("IoT/Micro")),
)

val durationOptions = listOf("45 Menit", "1 Jam 30 Menit", "2 Jam 15 Menit", "3 Jam", "Lainnya")
val categoryList    = listOf("Semua", "Networking", "Fiber Optic", "IoT/Micro", "Tools")


@Composable
fun HomeScreen(
    onNotificationClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onBorrowClick: (String) -> Unit = {},
    onLanjutPinjam: (InventoryItemUi, String) -> Unit = { _, _ -> },
    onLihatDetail: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedCategory by remember { mutableStateOf("Semua") }
    var selectedItem by remember { mutableStateOf<InventoryItemUi?>(null) }
    var selectedDuration by remember { mutableStateOf("45 Menit") }

    val availableItems = remember(uiState.items) {
        uiState.items.filter { it.status == ItemStatusUi.AVAILABLE }
    }

    val filteredItems = remember(selectedCategory, uiState.items) {
        if (selectedCategory == "Semua") uiState.items
        else uiState.items.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            DarkHeader(
                userName = uiState.userName,
                userInitials = uiState.userInitials,
                onSearchClick = onSearchClick,
                onNotificationClick = onNotificationClick
            )
        }

        item {
            QuickLoanCard(
                selectedItem = selectedItem,
                selectedDuration = selectedDuration,
                onItemSelected = { selectedItem = it },
                onDurationSelected = { selectedDuration = it },
                onLanjutPinjam = {
                    if (selectedItem != null) {
                        onLanjutPinjam(selectedItem!!, selectedDuration)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-20).dp),
                availableItems = availableItems
            )
        }

        item {
            InfoBanner(
                onLihatDetail = onLihatDetail,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Text(
                text = "Cari Barang Praktikum",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            CategoryChips(
                categories = categoryList,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (uiState.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onBackground)
                }
            }
        } else if (filteredItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Barang tidak ditemukan",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                InventoryItemRow(
                    item = item,
                    onCardClick = { onItemClick(item.id) },
                    onBorrowClick = { onBorrowClick(item.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    filteredItems: List<InventoryItemUi>,
    isLoading: Boolean,
    onItemClick: (String) -> Unit,
    onBorrowClick: (String) -> Unit,
    onLihatDetail: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            InfoBanner(
                onLihatDetail = onLihatDetail,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Text(
                text = "Cari Barang Praktikum",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            CategoryChips(
                categories = categoryList,
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Loading state
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onBackground)
                }
            }
        }
        // Empty state
        else if (filteredItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Barang tidak ditemukan",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        // Items list
        else {
            items(filteredItems, key = { it.id }) { item ->
                InventoryItemRow(
                    item = item,
                    onCardClick = { onItemClick(item.id) },
                    onBorrowClick = { onBorrowClick(item.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}

@Composable
private fun InfoBanner(
    onLihatDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = StatusPendingContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = StatusPending,
                modifier = Modifier.size(20.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Yuk, baca dulu ketentuan biar praktik kamu makin lancar!",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )

                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onLihatDetail
                        )
                ) {
                    Text(
                        text = "Lihat Detail →",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = StatusPending
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChips(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { cat ->
            val isSelected = cat == selectedCategory
            Surface(
                onClick = { onCategorySelected(cat) },
                shape = RoundedCornerShape(100.dp),
                color = if (isSelected) Black80 else MaterialTheme.colorScheme.surface,
                border = if (!isSelected)
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                else null
            ) {
                Text(
                    text = cat,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
fun InventoryItemRow(
    item: InventoryItemUi,
    onCardClick: () -> Unit,
    onBorrowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (item.status) {
        ItemStatusUi.AVAILABLE   -> StatusAvailable
        ItemStatusUi.BORROWED    -> StatusBorrowed
        ItemStatusUi.UNAVAILABLE -> StatusOverdue
    }
    val isBorrowable = item.status == ItemStatusUi.AVAILABLE

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            if (item.imageUrl != null) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2,
                        contentDescription = null,
                        tint = Gray50,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.status.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    text = "${item.stock} Tersedia",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (item.tags.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.tags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        if (item.status == ItemStatusUi.BORROWED) {
            OutlinedButton(
                onClick = onCardClick,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier.height(36.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = "Lihat",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            Button(
                onClick = onBorrowClick,
                enabled = isBorrowable,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier.height(36.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Black80,
                    contentColor   = White,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    disabledContentColor   = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(
                    text = "Pinjam",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}