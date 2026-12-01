package com.example.ui.screens

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.ReminderSettings
import com.example.data.local.WidgetGlassStyle
import com.example.data.remote.GoogleAuthManager
import com.example.data.repository.SyncState
import com.example.notifications.FormaNotificationHelper
import com.example.notifications.ReminderSlot
import com.example.ui.KalaUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.KalaCard
import com.example.ui.theme.KalaMonoMetricStyle
import com.example.ui.theme.KalaThemeTokens
import com.example.ui.theme.ThemePreference
import com.example.widgets.FormaChecklistWidgetReceiver
import com.example.widgets.FormaFocusWidgetReceiver
import com.example.widgets.FormaHeatmapWidgetReceiver
import com.example.widgets.FormaMomentumWidgetReceiver
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataSyncScreen(
    uiState: KalaUiState,
    currentUser: FirebaseUser?,
    onSyncNow: () -> Unit,
    onBeforeSignOut: suspend () -> Unit,
    onAuthSuccess: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onUpdateReminderSettings: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onSendTestNotification: () -> Unit,
    onSelectWidgetGlassStyle: (WidgetGlassStyle) -> Unit,
    onSelectDefaultFocusHabit: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = KalaThemeTokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isAuthLoading by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<ReminderSlot?>(null) }
    var sendTestAfterPermission by remember { mutableStateOf(false) }
    var hasNotifPermission by remember {
        mutableStateOf(FormaNotificationHelper.hasNotificationPermission(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = FormaNotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted && FormaNotificationHelper.hasNotificationPermission(context)
        if (hasNotifPermission) {
            onUpdateReminderSettings { it }
            if (sendTestAfterPermission) {
                sendTestAfterPermission = false
                onSendTestNotification()
            } else {
                onShowMessage("Pengingat FORMA diaktifkan.")
            }
        } else {
            sendTestAfterPermission = false
            onShowMessage("Izin notifikasi belum diberikan. Anda dapat mengaktifkannya di Pengaturan sistem.")
        }
    }

    val settings = uiState.reminderSettings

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
                        text = "FORMA · PREFERENSI & CLOUD",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Setelan & Data",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // Dedicated Reminders & Notifications Section
            item(key = "reminders_section") {
                EditorialSectionHeader(
                    title = "Pengingat & Notifikasi",
                    trailingCount = if (settings.masterEnabled) "Aktif" else "Nonaktif",
                )
                Spacer(modifier = Modifier.height(10.dp))
                KalaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (settings.masterEnabled) MaterialTheme.colorScheme.primaryContainer
                                    else tokens.recessedSurface
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (settings.masterEnabled) Icons.Rounded.NotificationsActive
                                else Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = if (settings.masterEnabled) MaterialTheme.colorScheme.primary
                                else tokens.inkMuted,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pengingat Rutin & Rekap Malam",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Kirim ringkasan agenda tertunda beserta tombol Tandai Selesai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.masterEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateReminderSettings { it.copy(masterEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("reminder_master_switch"),
                        )
                    }

                    if (!hasNotifPermission) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = tokens.ochreContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Izin notifikasi belum aktif",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tokens.ochreOnContainer,
                                    )
                                    Text(
                                        text = "Izinkan notifikasi agar FORMA dapat mengingatkan Anda.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.ochreOnContainer.copy(alpha = 0.85f),
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            sendTestAfterPermission = false
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                            }
                                            context.startActivity(intent)
                                        }
                                    },
                                    modifier = Modifier.testTag("grant_notification_permission_button"),
                                ) {
                                    Text("Aktifkan", color = tokens.ochreOnContainer)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = tokens.hairlineBorder)

                    ReminderSlot.entries.forEachIndexed { index, slot ->
                        val slotEnabled = when (slot) {
                            ReminderSlot.MORNING -> settings.morningEnabled
                            ReminderSlot.AFTERNOON -> settings.afternoonEnabled
                            ReminderSlot.EVENING -> settings.eveningEnabled
                            ReminderSlot.NIGHT_RECAP -> settings.nightRecapEnabled
                        }
                        val slotMinutes = slot.minutesFromMidnight(settings)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                                .alpha(if (settings.masterEnabled) 1f else 0.5f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = slot.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = slot.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = tokens.recessedSurface,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, tokens.hairlineBorder, RoundedCornerShape(10.dp))
                                    .clickable(enabled = settings.masterEnabled) {
                                        editingSlot = slot
                                    }
                                    .testTag("slot_time_${slot.name.lowercase()}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = "Ubah jam ${slot.title}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = ReminderSlot.formatMinutes(slotMinutes),
                                        style = KalaMonoMetricStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            Switch(
                                checked = slotEnabled,
                                enabled = settings.masterEnabled,
                                onCheckedChange = { checked ->
                                    onUpdateReminderSettings { cur ->
                                        when (slot) {
                                            ReminderSlot.MORNING -> cur.copy(morningEnabled = checked)
                                            ReminderSlot.AFTERNOON -> cur.copy(afternoonEnabled = checked)
                                            ReminderSlot.EVENING -> cur.copy(eveningEnabled = checked)
                                            ReminderSlot.NIGHT_RECAP -> cur.copy(nightRecapEnabled = checked)
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("slot_switch_${slot.name.lowercase()}"),
                            )
                        }
                        if (index < ReminderSlot.entries.lastIndex) {
                            HorizontalDivider(color = tokens.hairlineBorder.copy(alpha = 0.65f))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                                sendTestAfterPermission = true
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_notification_button"),
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Kirim Notifikasi Uji Coba")
                    }
                }
            }

            // Home Screen Liquid Glass Widgets Hub
            item(key = "home_widgets_section") {
                EditorialSectionHeader(
                    title = "Widget Layar Utama",
                    trailingCount = "4 Bentuk",
                )
                Spacer(modifier = Modifier.height(10.dp))
                KalaCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gaya Liquid Glass",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Kaca semi-transparan dengan kilau tepi agar wallpaper HP tetap terlihat lembut.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live 4-preset Liquid Glass swatches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WidgetGlassStyle.entries.forEach { style ->
                            val selected = uiState.widgetGlassStyle == style
                            val previewFill = when (style) {
                                WidgetGlassStyle.CLEAR -> Color(0x55FFFFFF)
                                WidgetGlassStyle.FROST_LIGHT -> Color(0xB8FAF6F0)
                                WidgetGlassStyle.SMOKED_DARK -> Color(0xA61B1714)
                                WidgetGlassStyle.WARM_TINT -> Color(0xA8F2DFCF)
                            }
                            val previewText = when (style) {
                                WidgetGlassStyle.FROST_LIGHT, WidgetGlassStyle.WARM_TINT -> Color(0xFF1F1B18)
                                WidgetGlassStyle.CLEAR, WidgetGlassStyle.SMOKED_DARK -> Color(0xFFFFFFFF)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                                tokens.sageAccent.copy(alpha = 0.45f),
                                            )
                                        )
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else tokens.hairlineBorder,
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .clickable { onSelectWidgetGlassStyle(style) }
                                    .padding(6.dp)
                                    .testTag("widget_glass_${style.key}"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(previewFill)
                                        .border(1.dp, Color(0x88FFFFFF), RoundedCornerShape(10.dp))
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = previewText,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.activeHabits.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Kebiasaan untuk Widget Fokus",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.activeHabits, key = { "focus_pick_${it.id}" }) { habit ->
                                val isPicked = uiState.defaultFocusHabitId == habit.id ||
                                    (uiState.defaultFocusHabitId == null && uiState.activeHabits.firstOrNull()?.id == habit.id)
                                FilterChip(
                                    selected = isPicked,
                                    onClick = { onSelectDefaultFocusHabit(habit.id) },
                                    label = { Text(habit.title, maxLines = 1) },
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = tokens.hairlineBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    val widgetSpecs = listOf(
                        Triple(
                            "Ringkasan Momentum",
                            "2×2 · Cincin progres, streak, & tombol +",
                            FormaMomentumWidgetReceiver::class.java,
                        ),
                        Triple(
                            "Checklist Harian",
                            "4×3 · Centang langsung kebiasaan & to-do",
                            FormaChecklistWidgetReceiver::class.java,
                        ),
                        Triple(
                            "Heatmap Konsistensi",
                            "4×2 · Kisi 12 minggu & skor konsistensi",
                            FormaHeatmapWidgetReceiver::class.java,
                        ),
                        Triple(
                            "Fokus Satu Kebiasaan",
                            "2×1 · Kapsul ringkas aksi 1-ketuk",
                            FormaFocusWidgetReceiver::class.java,
                        ),
                    )

                    widgetSpecs.forEachIndexed { idx, (title, subtitle, receiverClass) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            val appWidgetManager = AppWidgetManager.getInstance(context)
                                            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                                                val provider = ComponentName(context, receiverClass)
                                                appWidgetManager.requestPinAppWidget(provider, null, null)
                                                onShowMessage("Ikuti konfirmasi sistem untuk memasang widget $title.")
                                            } else {
                                                onShowMessage("Tahan layar utama → pilih Widget → cari FORMA untuk memasang $title.")
                                            }
                                        } else {
                                            onShowMessage("Tahan layar utama → pilih Widget → cari FORMA untuk memasang $title.")
                                        }
                                    }
                                    .testTag("pin_widget_${idx}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddToHomeScreen,
                                        contentDescription = "Pasang $title",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "Pasang",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                        if (idx < widgetSpecs.lastIndex) {
                            HorizontalDivider(color = tokens.hairlineBorder.copy(alpha = 0.55f))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Catatan: Android tidak mendukung blur real-time wallpaper pada widget pihak ketiga; gaya kaca menggunakan lapisan transparan bertingkat.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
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

            // Editorial & iOS Liquid Glass Theme Picker
            item(key = "theme_section") {
                EditorialSectionHeader(
                    title = "Tampilan & Gaya UI",
                    trailingCount = if (uiState.themePreference.isGlass) "Liquid Glass" else "Editorial",
                )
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
                            text = "Kertas Editorial",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    val editorialThemes = listOf(
                        ThemePreference.SYSTEM,
                        ThemePreference.LIGHT,
                        ThemePreference.DARK,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        editorialThemes.forEach { pref ->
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
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = tokens.hairlineBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Liquid Glass (Gaya iOS)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Kartu kaca bening reflektif, dock mengambang, dan latar cahaya buram lembut.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val glassThemes = listOf(
                        ThemePreference.LIQUID_GLASS_LIGHT,
                        ThemePreference.LIQUID_GLASS_DARK,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        glassThemes.forEach { pref ->
                            val selected = uiState.themePreference == pref
                            val isDarkGlass = pref == ThemePreference.LIQUID_GLASS_DARK
                            val backdropColors = if (isDarkGlass) {
                                listOf(Color(0xFF141B29), Color(0xFF3E2422), Color(0xFF162C27))
                            } else {
                                listOf(Color(0xFFE7EFFA), Color(0xFFF6DCD4), Color(0xFFD9EDE1))
                            }
                            val cardGlassFill = if (isDarkGlass) Color(0x7A1B2230) else Color(0x9CFFFFFF)
                            val labelColor = if (isDarkGlass) Color(0xFFF6F8FC) else Color(0xFF14171F)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(backdropColors))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else tokens.hairlineBorder,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clickable { onSelectTheme(pref) }
                                    .padding(8.dp)
                                    .testTag("theme_option_${pref.key.lowercase()}"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(cardGlassFill)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color.White.copy(alpha = if (isDarkGlass) 0.22f else 0.55f),
                                                    Color.Transparent,
                                                )
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = if (isDarkGlass) 0.45f else 0.90f),
                                            RoundedCornerShape(12.dp),
                                        )
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = pref.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = labelColor,
                                        maxLines = 1,
                                    )
                                }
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

    val slotToEdit = editingSlot
    if (slotToEdit != null) {
        val currentMinutes = slotToEdit.minutesFromMidnight(settings)
        val timePickerState = rememberTimePickerState(
            initialHour = (currentMinutes / 60).coerceIn(0, 23),
            initialMinute = (currentMinutes % 60).coerceIn(0, 59),
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { editingSlot = null },
            title = {
                Text(
                    text = "Atur Jam ${slotToEdit.title}",
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updatedMinutes = timePickerState.hour * 60 + timePickerState.minute
                        onUpdateReminderSettings { cur ->
                            when (slotToEdit) {
                                ReminderSlot.MORNING -> cur.copy(morningMinutes = updatedMinutes)
                                ReminderSlot.AFTERNOON -> cur.copy(afternoonMinutes = updatedMinutes)
                                ReminderSlot.EVENING -> cur.copy(eveningMinutes = updatedMinutes)
                                ReminderSlot.NIGHT_RECAP -> cur.copy(nightRecapMinutes = updatedMinutes)
                            }
                        }
                        editingSlot = null
                    },
                    modifier = Modifier.testTag("confirm_time_picker_button"),
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSlot = null }) {
                    Text("Batal")
                }
            },
        )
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
