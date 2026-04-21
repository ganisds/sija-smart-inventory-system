package com.smkn7smg.sijainventory.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smkn7smg.sijainventory.feature.home.InventoryItemUi
import com.smkn7smg.sijainventory.feature.home.ItemStatusUi
import com.smkn7smg.sijainventory.feature.home.durationOptions
import com.smkn7smg.sijainventory.ui.theme.Black80
import com.smkn7smg.sijainventory.ui.theme.Gray50
import com.smkn7smg.sijainventory.ui.theme.StatusAvailable
import com.smkn7smg.sijainventory.ui.theme.StatusBorrowed
import com.smkn7smg.sijainventory.ui.theme.StatusOverdue
import com.smkn7smg.sijainventory.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickLoanCard(
    selectedItem: InventoryItemUi?,
    selectedDuration: String,
    availableItems: List<InventoryItemUi>,
    onItemSelected: (InventoryItemUi) -> Unit,
    onDurationSelected: (String) -> Unit,
    onLanjutPinjam: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedItem by remember { mutableStateOf(false) }
    var expandedDuration by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .offset(y = (-20).dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp,
            pressedElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ItemSelectionDropdown(
                selectedItem = selectedItem,
                expanded = expandedItem,
                onExpandedChange = { expandedItem = it },
                availableItems = availableItems,
                onItemSelected = onItemSelected
            )

            DurationSelectionDropdown(
                selectedDuration = selectedDuration,
                expanded = expandedDuration,
                onExpandedChange = { expandedDuration = it },
                onDurationSelected = onDurationSelected
            )

            DurationChips(
                selectedDuration = selectedDuration,
                onDurationSelected = onDurationSelected
            )

            Button(
                onClick = onLanjutPinjam,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = selectedItem != null && selectedDuration.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Black80,
                    contentColor = White,
                    disabledContainerColor = Black80.copy(alpha = 0.5f),
                    disabledContentColor = White.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    text = "Lanjut Pinjam",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemSelectionDropdown(
    selectedItem: InventoryItemUi?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    availableItems: List<InventoryItemUi>,
    onItemSelected: (InventoryItemUi) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange
    ) {
        OutlinedTextField(
            value = selectedItem?.name ?: "",
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            placeholder = {
                Text(
                    text = "Pilih barang...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            label = {
                Text(
                    text = "Barang yang Dipinjam",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Inventory2,
                    contentDescription = null,
                    tint = Gray50,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            availableItems.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${item.status.label} • ${item.stock} tersedia",
                                style = MaterialTheme.typography.labelSmall,
                                color = when (item.status) {
                                    ItemStatusUi.AVAILABLE -> StatusAvailable
                                    ItemStatusUi.BORROWED -> StatusBorrowed
                                    ItemStatusUi.UNAVAILABLE -> StatusOverdue
                                }
                            )
                        }
                    },
                    onClick = {
                        onItemSelected(item)
                        onExpandedChange(false)
                    },
                    enabled = item.status == ItemStatusUi.AVAILABLE
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DurationSelectionDropdown(
    selectedDuration: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onDurationSelected: (String) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange
    ) {
        OutlinedTextField(
            value = selectedDuration,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            placeholder = {
                Text(
                    text = "Tentukan durasi pinjam...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            label = {
                Text(
                    text = "Durasi Peminjaman",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = Gray50,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            durationOptions.forEach { duration ->
                DropdownMenuItem(
                    text = { Text(duration) },
                    onClick = {
                        onDurationSelected(duration)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DurationChips(
    selectedDuration: String,
    onDurationSelected: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        durationOptions.forEach { dur ->
            val isSelected = dur == selectedDuration
            Surface(
                onClick = { onDurationSelected(dur) },
                shape = RoundedCornerShape(100.dp),
                color = if (isSelected) Black80 else MaterialTheme.colorScheme.surfaceContainerLow,
                border = if (!isSelected)
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                else null
            ) {
                Text(
                    text = dur,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}