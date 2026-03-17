package com.smkn7smg.sijainventory.feature.profile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

// ─── Menu data ────────────────────────────────────────────────────────────────

data class ProfileMenuItem(
    val icon: ImageVector,
    val label: String,
    val badge: String? = null,
    val isDestructive: Boolean = false,
    val onClick: () -> Unit = {}
)

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun ProfileScreen(
    onLogout: () -> Unit = {},
    onEditProfile: () -> Unit = {},
    onLoanHistory: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    onAbout: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    val mainMenuItems = listOf(
        ProfileMenuItem(Icons.Outlined.Person, "Edit Profil", onClick = onEditProfile),
        ProfileMenuItem(Icons.Outlined.History, "Riwayat Peminjaman", onClick = onLoanHistory),
        ProfileMenuItem(Icons.Outlined.Notifications, "Pengaturan Notifikasi"),
        ProfileMenuItem(Icons.Outlined.Badge, "Kartu Siswa / ID"),
    )

    val secondaryMenuItems = listOf(
        ProfileMenuItem(Icons.Outlined.Lock, "Ubah Password", onClick = onChangePassword),
        ProfileMenuItem(Icons.Outlined.Help, "Bantuan & FAQ"),
        ProfileMenuItem(Icons.Outlined.Info, "Tentang Aplikasi", onClick = onAbout),
        ProfileMenuItem(Icons.Outlined.PrivacyTip, "Kebijakan Privasi"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        // ── Header banner ────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                )
        )

        // ── Avatar + name (overlapping banner) ───────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-52).dp)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Avatar circle
            Surface(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                border = BorderStroke(3.dp, MaterialTheme.colorScheme.surface)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (uiState.avatarUrl != null) {
                        // Load from Coil: AsyncImage(model = uiState.avatarUrl, ...)
                        Text(
                            text = uiState.initials,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = uiState.initials,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text(
                text = uiState.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${uiState.nisOrEmail} · ${uiState.role}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Stats row
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChip(
                    modifier = Modifier.weight(1f),
                    value = uiState.activeLoanCount.toString(),
                    label = "Pinjaman Aktif"
                )
                StatChip(
                    modifier = Modifier.weight(1f),
                    value = uiState.totalLoanCount.toString(),
                    label = "Total Pinjaman"
                )
                StatChip(
                    modifier = Modifier.weight(1f),
                    value = uiState.pendingCount.toString(),
                    label = "Menunggu"
                )
            }
        }

        // Space consumed by the negative offset
        Spacer(modifier = Modifier.height((-40).dp + 12.dp))

        // ── Menu groups ──────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProfileMenuGroup(items = mainMenuItems)
            ProfileMenuGroup(items = secondaryMenuItems)

            // Logout
            ProfileMenuGroup(
                items = listOf(
                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        label = "Keluar",
                        isDestructive = true,
                        onClick = { showLogoutDialog = true }
                    )
                )
            )

            // App version
            Text(
                text = "Versi 1.0.0 · SIJA Smart Inventory",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 12.dp)
            )
        }
    }

    // ── Logout confirm dialog ────────────────────────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null) },
            title = { Text("Keluar dari akun?") },
            text = { Text("Anda akan keluar dari SIJA Smart Inventory. Pastikan semua peminjaman aktif sudah dikembalikan.") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout(onLogout)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

// ─── Menu group card ──────────────────────────────────────────────────────────

@Composable
private fun ProfileMenuGroup(items: List<ProfileMenuItem>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column {
            items.forEachIndexed { index, item ->
                ProfileMenuRow(item = item)
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(item: ProfileMenuItem) {
    val contentColor = if (item.isDestructive)
        MaterialTheme.colorScheme.error
    else MaterialTheme.colorScheme.onSurface

    Surface(
        onClick = item.onClick,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = if (item.isDestructive)
                    MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = item.label,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )
            if (item.badge != null) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = item.badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ─── Stat chip ────────────────────────────────────────────────────────────────

@Composable
private fun StatChip(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}