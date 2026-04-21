package com.smkn7smg.sijainventory.feature.borrow

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smkn7smg.sijainventory.feature.home.InventoryItemUi
import com.smkn7smg.sijainventory.feature.home.ItemStatusUi
import com.smkn7smg.sijainventory.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*


enum class LoanType(val label: String) {
    IMMEDIATE("Segera"),
    SCHEDULED("Dijadwalkan")
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BorrowFormScreen(
    itemId: String,
    preSelectedDuration: String = "",
    onBackClick: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: BorrowFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(itemId) {
        viewModel.loadItem(itemId)
        if (preSelectedDuration.isNotBlank()) {
            viewModel.updateDuration(preSelectedDuration)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pinjam Barang",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Kembali",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Black80)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    InfoBannerForm(
                        onLihatDetail = { /* Navigate to terms */ },
                        modifier = Modifier.padding(16.dp)
                    )
                }

                item {
                    uiState.item?.let { item ->
                        ItemInfoCard(item = item)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.fullName,
                            onValueChange = viewModel::updateFullName,
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text(
                                    "Nama Lengkap",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            placeholder = { Text("Masukkan nama lengkapmu") },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Person,
                                    null,
                                    tint = Gray50
                                )
                            },
                            isError = uiState.fullNameError != null,
                            supportingText = uiState.fullNameError?.let { { Text(it) } },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )

                        ExposedDropdownMenuBox(
                            expanded = uiState.kelasExpanded,
                            onExpandedChange = viewModel::toggleKelasExpanded
                        ) {
                            OutlinedTextField(
                                value = uiState.selectedKelas,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                label = {
                                    Text(
                                        "Kelas",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                placeholder = { Text("Pilih Kelas") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.School,
                                        null,
                                        tint = Gray50
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = uiState.kelasExpanded)
                                },
                                isError = uiState.kelasError != null,
                                supportingText = uiState.kelasError?.let { { Text(it) } },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )

                            ExposedDropdownMenu(
                                expanded = uiState.kelasExpanded,
                                onDismissRequest = { viewModel.toggleKelasExpanded(false) }
                            ) {
                                viewModel.kelasOptions.forEach { kelas ->
                                    DropdownMenuItem(
                                        text = { Text(kelas) },
                                        onClick = {
                                            viewModel.updateKelas(kelas)
                                            viewModel.toggleKelasExpanded(false)
                                        }
                                    )
                                }
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Tipe Peminjaman",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                "Pilih 'Segera' untuk praktik saat ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FilterChip(
                                    selected = uiState.loanType == LoanType.IMMEDIATE,
                                    onClick = { viewModel.updateLoanType(LoanType.IMMEDIATE) },
                                    label = { Text("Segera") },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Black80,
                                        selectedLabelColor = White
                                    )
                                )

                                FilterChip(
                                    selected = uiState.loanType == LoanType.SCHEDULED,
                                    onClick = { viewModel.updateLoanType(LoanType.SCHEDULED) },
                                    label = { Text("Dijadwalkan") },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Black80,
                                        selectedLabelColor = White
                                    )
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Durasi Peminjaman",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // Duration Chips
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                viewModel.durationOptions.forEach { duration ->
                                    val isSelected = duration == uiState.selectedDuration
                                    Surface(
                                        onClick = { viewModel.updateDuration(duration) },
                                        shape = RoundedCornerShape(100.dp),
                                        color = if (isSelected) Black80 else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = if (!isSelected)
                                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        else null
                                    ) {
                                        Text(
                                            duration,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (isSelected) White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            if (uiState.selectedDuration == "Lainnya") {
                                OutlinedTextField(
                                    value = uiState.customDuration,
                                    onValueChange = viewModel::updateCustomDuration,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Masukkan durasi (contoh: 4 Jam, 2 Hari)") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                        focusedBorderColor = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Jumlah Barang",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                "Tentukan jumlah unit yang ingin dipinjam.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = viewModel::decreaseQuantity,
                                    enabled = uiState.quantity > 1,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Icon(
                                        Icons.Outlined.Remove,
                                        "Kurangi",
                                        tint = if (uiState.quantity > 1) Black80 else Gray50
                                    )
                                }

                                Text(
                                    uiState.quantity.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(48.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )

                                IconButton(
                                    onClick = viewModel::increaseQuantity,
                                    enabled = uiState.quantity < (uiState.item?.stock ?: 0),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Icon(
                                        Icons.Outlined.Add,
                                        "Tambah",
                                        tint = if (uiState.quantity < (uiState.item?.stock ?: 0)) Black80 else Gray50
                                    )
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                Text(
                                    "Max: ${uiState.item?.stock ?: 0} unit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val quantityError = uiState.quantityError
                            if (quantityError != null) {
                                Text(
                                    quantityError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Alasan Peminjaman",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                viewModel.reasonOptions.forEach { reason ->
                                    val isSelected = reason == uiState.selectedReason
                                    Surface(
                                        onClick = { viewModel.updateReason(reason) },
                                        shape = RoundedCornerShape(100.dp),
                                        color = if (isSelected) Black80 else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = if (!isSelected)
                                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        else null
                                    ) {
                                        Text(
                                            reason,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (isSelected) White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            if (uiState.selectedReason == "Lainnya") {
                                OutlinedTextField(
                                    value = uiState.customReason,
                                    onValueChange = viewModel::updateCustomReason,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Tuliskan alasan lainnya...") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                        focusedBorderColor = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }

                        if (uiState.loanType == LoanType.SCHEDULED) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    "Tanggal Peminjaman",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                DatePickerField(
                                    selectedDate = uiState.scheduledDate,
                                    onDateSelected = viewModel::updateScheduledDate
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { viewModel.submitLoan(onSubmitSuccess) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !uiState.isSubmitting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Black80,
                                contentColor = White
                            )
                        ) {
                            if (uiState.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Ajukan Peminjaman",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoBannerForm(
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Info,
                null,
                tint = StatusPending,
                modifier = Modifier.size(20.dp)
            )

            Text(
                "Yuk, baca dulu ketentuan biar praktik kamu makin lancar!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = onLihatDetail,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    "Lihat Detail",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = StatusPending
                )
            }
        }
    }
}

@Composable
fun ItemInfoCard(item: InventoryItemUi) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.Inventory2,
                        null,
                        tint = Black80,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = when (item.status) {
                            ItemStatusUi.AVAILABLE -> StatusAvailable
                            ItemStatusUi.BORROWED -> StatusBorrowed
                            ItemStatusUi.UNAVAILABLE -> StatusOverdue
                        }
                    )
                    Text(
                        "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${item.stock} Tersedia",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (item.tags.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.tags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    selectedDate: Long?,
    onDateSelected: (Long) -> Unit
) {
    val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id"))
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate ?: System.currentTimeMillis()
    )

    OutlinedTextField(
        value = if (selectedDate != null) dateFormat.format(Date(selectedDate)) else "",
        onValueChange = {},
        readOnly = true,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Pilih tanggal") },
        leadingIcon = {
            Icon(Icons.Outlined.CalendarToday, null, tint = Gray50)
        },
        trailingIcon = {
            IconButton(onClick = { showDatePicker = true }) {
                Icon(Icons.Outlined.ArrowDropDown, null)
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedBorderColor = MaterialTheme.colorScheme.onSurface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { timestamp ->
                            onDateSelected(timestamp)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(
                state = datePickerState
            )
        }
    }
}