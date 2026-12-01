package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.remote.GoogleAuthManager
import com.example.data.repository.SyncState
import com.example.ui.KalaUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.KalaCard
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens
import com.example.ui.theme.ThemePreference
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DataSyncScreen(
    uiState: KalaUiState,
    currentUser: FirebaseUser?,
    onSyncNow: () -> Unit,
    onBeforeSignOut: suspend () -> Unit,
    onAuthSuccess: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isAuthLoading by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "data_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "PENYIMPANAN & PREFERENSI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Data & Akun Google",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // Local-first summary card
            item(key = "local_storage_card") {
                KalaCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhoneAndroid,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Penyimpanan Lokal (Default)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Semua kebiasaan dan tugas langsung tersimpan luring di perangkat ini tanpa wajib login.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LocalStatChip(
                            label = "Kebiasaan",
                            value = "${uiState.activeHabits.size + uiState.archivedHabits.size}",
                            modifier = Modifier.weight(1f),
                        )
                        LocalStatChip(
                            label = "Log Tuntas",
                            value = "${uiState.totalLogCount}",
                            modifier = Modifier.weight(1f),
                        )
                        LocalStatChip(
                            label = "Tugas",
                            value = "${uiState.totalTodoCount}",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Google Cloud Sync Card
            item(key = "google_sync_card") {
                KalaCard(
                    containerColor = if (currentUser != null) tokens.sageContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    borderColor = if (currentUser != null) tokens.sageAccent.copy(alpha = 0.45f)
                    else tokens.hairlineBorder,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (currentUser != null) tokens.sageContainer else tokens.recessedSurface
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (currentUser != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = if (currentUser != null) tokens.sageAccent else MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (currentUser != null) "Sinkronisasi Google Aktif" else "Cadangan & Sync Google (Opsional)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (currentUser != null) {
                                    "Terhubung sebagai ${currentUser.email ?: currentUser.displayName ?: "Akun Google"}"
                                } else {
                                    "Hubungkan akun Google kapan saja untuk mencadangkan progres dan menyinkronkan antar perangkat."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (currentUser == null) {
                        Button(
                            onClick = {
                                isAuthLoading = true
                                GoogleAuthManager.onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = {
                                        isAuthLoading = false
                                        onAuthSuccess()
                                        onShowMessage("Akun Google terhubung. Menyinkronkan data...")
                                    },
                                    onAuthError = { msg ->
                                        isAuthLoading = false
                                        onShowMessage(msg)
                                    },
                                    onAuthCancelled = {
                                        isAuthLoading = false
                                    },
                                )
                            },
                            enabled = !isAuthLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("google_sign_in_button"),
                        ) {
                            if (isAuthLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Menghubungkan...")
                            } else {
                                Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Masuk dengan Google")
                            }
                        }
                    } else {
                        val lastSyncText = remember(uiState.lastSyncMillis, uiState.syncState) {
                            when (val st = uiState.syncState) {
                                SyncState.Syncing -> "Sedang menyinkronkan..."
                                is SyncState.Error -> "Galat sinkronisasi: ${st.message}"
                                else -> {
                                    val ms = uiState.lastSyncMillis
                                    if (ms != null) {
                                        val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                                        "Terakhir tersinkron: ${fmt.format(Date(ms))}"
                                    } else {
                                        "Sinkronisasi real-time aktif"
                                    }
                                }
                            }
                        }
                        Text(
                            text = lastSyncText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onSyncNow,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sync_now_button"),
                            ) {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sinkronkan")
                            }
                            OutlinedButton(
                                onClick = {
                                    GoogleAuthManager.signOut(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onBeforeSignOut = onBeforeSignOut,
                                        onSignOutComplete = {
                                            onShowMessage("Akun Google diputuskan. Data tetap aman di perangkat.")
                                        },
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("google_sign_out_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Keluar")
                            }
                        }
                    }
                }
            }

            // Editorial Theme Picker
            item(key = "theme_section") {
                EditorialSectionHeader(title = "Tampilan Editorial")
                Spacer(modifier = Modifier.height(10.dp))
                KalaCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Palet Kertas & Tinta",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemePreference.entries.forEach { pref ->
                            val selected = uiState.themePreference == pref
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else tokens.recessedSurface
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else tokens.hairlineBorder,
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onSelectTheme(pref) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                                    .testTag("theme_option_${pref.key.lowercase()}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = pref.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            // Privacy Guarantee Note
            item(key = "privacy_note") {
                KalaCard(containerColor = tokens.recessedSurface.copy(alpha = 0.55f), contentPadding = 14.dp) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = tokens.sageAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Data lokal Anda tersimpan di SQLite perangkat. Saat sinkronisasi Google diaktifkan, setiap catatan diisolasi secara ketat hanya untuk akun Google Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(tokens.recessedSurface)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = KalaMonoMetricStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
