package me.joxquin.notivas.ui.ajustes.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.settings_notif_section_title
import me.joxquin.notivas.shared.resources.settings_notif_new_content_title
import me.joxquin.notivas.shared.resources.notif_new_assignments_title
import me.joxquin.notivas.shared.resources.notif_new_assignments_desc
import me.joxquin.notivas.shared.resources.notif_new_quizzes_title
import me.joxquin.notivas.shared.resources.notif_new_quizzes_desc
import me.joxquin.notivas.shared.resources.notif_new_foros_title
import me.joxquin.notivas.shared.resources.notif_new_foros_desc
import me.joxquin.notivas.shared.resources.notif_24h_title
import me.joxquin.notivas.shared.resources.notif_24h_desc
import me.joxquin.notivas.shared.resources.notif_3h_title
import me.joxquin.notivas.shared.resources.notif_3h_desc
import me.joxquin.notivas.shared.resources.notif_30m_title
import me.joxquin.notivas.shared.resources.notif_30m_desc
import me.joxquin.notivas.shared.resources.sync_interval_title
import me.joxquin.notivas.shared.resources.sync_interval_desc
import me.joxquin.notivas.shared.resources.sync_interval_dialog_title
import me.joxquin.notivas.shared.resources.sync_interval_dialog_desc
import me.joxquin.notivas.shared.resources.sync_interval_15m
import me.joxquin.notivas.shared.resources.sync_interval_30m
import me.joxquin.notivas.shared.resources.sync_interval_1h
import me.joxquin.notivas.shared.resources.sync_interval_3h
import me.joxquin.notivas.shared.resources.sync_interval_6h
import me.joxquin.notivas.shared.resources.sync_interval_custom_format
import me.joxquin.notivas.shared.resources.close
import me.joxquin.notivas.shared.resources.change
import me.joxquin.notivas.shared.resources.onboarding_battery_title
import me.joxquin.notivas.shared.resources.onboarding_battery_desc
import me.joxquin.notivas.shared.resources.onboarding_alarms_title
import me.joxquin.notivas.shared.resources.onboarding_alarms_desc
import me.joxquin.notivas.shared.resources.onboarding_miui_title
import me.joxquin.notivas.shared.resources.onboarding_miui_desc
import me.joxquin.notivas.shared.resources.onboarding_miui_autostart_btn
import me.joxquin.notivas.shared.resources.permission_status_granted
import me.joxquin.notivas.shared.resources.permission_status_action
import me.joxquin.notivas.shared.resources.settings_battery_desc
import me.joxquin.notivas.shared.resources.settings_alarms_desc
import me.joxquin.notivas.shared.resources.settings_miui_desc
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import me.joxquin.notivas.getPlatform
import me.joxquin.notivas.shared.resources.onboarding_notifications_title
import me.joxquin.notivas.shared.resources.settings_notifications_allowed
import me.joxquin.notivas.shared.resources.settings_notifications_blocked
import me.joxquin.notivas.shared.resources.cancel

@Composable
fun GranularNotificationsSection(
    notif24h: Boolean,
    notif3h: Boolean,
    notif30m: Boolean,
    notifNewAssignments: Boolean,
    notifNewQuizzes: Boolean,
    notifNewForos: Boolean,
    syncIntervalMinutes: Long,
    onNotif24hChange: (Boolean) -> Unit,
    onNotif3hChange: (Boolean) -> Unit,
    onNotif30mChange: (Boolean) -> Unit,
    onNotifNewAssignmentsChange: (Boolean) -> Unit,
    onNotifNewQuizzesChange: (Boolean) -> Unit,
    onNotifNewForosChange: (Boolean) -> Unit,
    onSyncIntervalChange: (Long) -> Unit,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier
) {
    val permissionManager = me.joxquin.notivas.util.rememberBackgroundPermissionManager()
    val showNotificationPermission = remember { getPlatform().name.startsWith("Android") }
    var isNotificationGranted by remember(permissionManager) {
        mutableStateOf(permissionManager.isNotificationPermissionGranted())
    }
    var isBatteryIgnored by remember(permissionManager) {
        mutableStateOf(permissionManager.isBatteryOptimizationIgnored())
    }
    var canScheduleAlarms by remember(permissionManager) {
        mutableStateOf(permissionManager.canScheduleExactAlarms())
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        isNotificationGranted = permissionManager.isNotificationPermissionGranted()
        isBatteryIgnored = permissionManager.isBatteryOptimizationIgnored()
        canScheduleAlarms = permissionManager.canScheduleExactAlarms()
    }

    val notificationPermissionSummary = stringResource(
        if (isNotificationGranted) Res.string.settings_notifications_allowed
        else Res.string.settings_notifications_blocked
    )

    val sync15 = stringResource(Res.string.sync_interval_15m)
    val sync30 = stringResource(Res.string.sync_interval_30m)
    val sync60 = stringResource(Res.string.sync_interval_1h)
    val sync180 = stringResource(Res.string.sync_interval_3h)
    val sync360 = stringResource(Res.string.sync_interval_6h)

    val syncOptions = remember(sync15, sync30, sync60, sync180, sync360) {
        listOf(
            15L to sync15,
            30L to sync30,
            60L to sync60,
            180L to sync180,
            360L to sync360
        )
    }

    val currentLabel = syncOptions.firstOrNull { it.first == syncIntervalMinutes }?.second
        ?: stringResource(Res.string.sync_interval_custom_format, syncIntervalMinutes)


    Column(modifier = modifier.fillMaxWidth()) {
        SmallTitle(text = stringResource(Res.string.settings_notif_section_title))
        MiuixCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            if (showNotificationPermission) {
                ArrowPreference(
                    title = stringResource(Res.string.onboarding_notifications_title),
                    summary = notificationPermissionSummary,
                    onClick = { permissionManager.openNotificationSettings() }
                )
            }
            SwitchPreference(
                title = stringResource(Res.string.notif_24h_title),
                summary = stringResource(Res.string.notif_24h_desc),
                checked = notif24h,
                onCheckedChange = onNotif24hChange
            )
            SwitchPreference(
                title = stringResource(Res.string.notif_3h_title),
                summary = stringResource(Res.string.notif_3h_desc),
                checked = notif3h,
                onCheckedChange = onNotif3hChange
            )
            SwitchPreference(
                title = stringResource(Res.string.notif_30m_title),
                summary = stringResource(Res.string.notif_30m_desc),
                checked = notif30m,
                onCheckedChange = onNotif30mChange
            )
            val selectedSyncIndex = syncOptions.indexOfFirst { it.first == syncIntervalMinutes }.coerceAtLeast(0)
            GlassDropdownPreference(
                title = stringResource(Res.string.sync_interval_title),
                summary = currentLabel,
                items = syncOptions.map { it.second },
                selectedIndex = selectedSyncIndex,
                onSelectedIndexChange = { index ->
                    onSyncIntervalChange(syncOptions[index].first)
                },
                backdrop = backdrop
            )
            ArrowPreference(
                title = stringResource(Res.string.onboarding_battery_title),
                summary = if (isBatteryIgnored) {
                    stringResource(Res.string.permission_status_granted)
                } else {
                    stringResource(Res.string.permission_status_action)
                },
                onClick = { permissionManager.requestIgnoreBatteryOptimization() }
            )
            ArrowPreference(
                title = stringResource(Res.string.onboarding_alarms_title),
                summary = if (canScheduleAlarms) {
                    stringResource(Res.string.permission_status_granted)
                } else {
                    stringResource(Res.string.permission_status_action)
                },
                onClick = { permissionManager.requestScheduleExactAlarms() }
            )
            if (permissionManager.isMiuiOrHyperOs()) {
                ArrowPreference(
                    title = stringResource(Res.string.onboarding_miui_title),
                    summary = stringResource(Res.string.onboarding_miui_autostart_btn),
                    onClick = { permissionManager.openMiuiAutostartSettings() }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        SmallTitle(text = stringResource(Res.string.settings_notif_new_content_title))
        MiuixCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            SwitchPreference(
                title = stringResource(Res.string.notif_new_assignments_title),
                summary = stringResource(Res.string.notif_new_assignments_desc),
                checked = notifNewAssignments,
                onCheckedChange = onNotifNewAssignmentsChange
            )
            SwitchPreference(
                title = stringResource(Res.string.notif_new_quizzes_title),
                summary = stringResource(Res.string.notif_new_quizzes_desc),
                checked = notifNewQuizzes,
                onCheckedChange = onNotifNewQuizzesChange
            )
            SwitchPreference(
                title = stringResource(Res.string.notif_new_foros_title),
                summary = stringResource(Res.string.notif_new_foros_desc),
                checked = notifNewForos,
                onCheckedChange = onNotifNewForosChange
            )
        }
    }
}
