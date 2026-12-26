package io.github.zzpby.tickcount.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.AppSettings
import io.github.zzpby.tickcount.data.CountdownEvent
import io.github.zzpby.tickcount.domain.upcomingOn
import io.github.zzpby.tickcount.notify.Reminders
import io.github.zzpby.tickcount.ui.components.BellIcon
import io.github.zzpby.tickcount.ui.components.CheckIcon
import io.github.zzpby.tickcount.ui.components.ChevronIcon
import io.github.zzpby.tickcount.ui.components.ChoicePill
import io.github.zzpby.tickcount.ui.components.ClockIcon
import io.github.zzpby.tickcount.ui.components.rememberDateFormatter
import io.github.zzpby.tickcount.ui.components.ScreenHeader
import io.github.zzpby.tickcount.ui.components.SectionLabel
import io.github.zzpby.tickcount.ui.theme.CardShape
import io.github.zzpby.tickcount.ui.theme.FieldShape
import io.github.zzpby.tickcount.ui.theme.Gutter
import io.github.zzpby.tickcount.ui.theme.PanelShape
import io.github.zzpby.tickcount.ui.theme.PillShape
import io.github.zzpby.tickcount.ui.theme.eventAccent
import io.github.zzpby.tickcount.ui.theme.hairline
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The reminder, and whether it will actually arrive.
 *
 * Laid out as a statement first and a list of facts second: the hero says when the next
 * notification is due, the two capsules under it say whether anything is standing in its way,
 * and the settings only appear once the reminder is on. A settings page that leads with
 * switches asks the reader to work out what they add up to.
 *
 * Refresh and the permission action sit directly under those capsules rather than at the foot of
 * the page: they are the two ways to clear a block, and a reader told "not allowed" should not
 * have to scroll past the whole reminder setup to find them.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationsScreen(
    settings: AppSettings,
    next: Reminders.Planned?,
    onRemind: (Boolean) -> Unit,
    onMinutes: (Int) -> Unit,
    onLead: (Int) -> Unit,
    onEventLead: (String, Int?) -> Unit,
    events: List<CountdownEvent>,
    onTest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    // Bumped by the refresh action: the permission is read from the system, and Compose has
    // no reason to re-read it when the user comes back from the system settings.
    var refreshKey by remember { mutableIntStateOf(0) }
    var timeDialogOpen by remember { mutableStateOf(false) }
    var leadDialogOpen by remember { mutableStateOf(false) }

    // Coming back from the system settings is the one moment the answer can change without
    // this screen hearing a click, and the system offers no callback for it.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refreshKey++ }

    // Read from the system, so it is re-read when the refresh action or a permission answer
    // says to. Which switch is missing decides what the screen can offer: below Android 13
    // there is no permission to ask for, and the system settings are the only way back.
    val granted = remember(refreshKey) { Reminders.canNotify(context) }
    val permissionMissing = remember(refreshKey) { Reminders.needsPermission(context) }
    val scheduled = settings.remind && next != null
    var eventQuery by rememberSaveable { mutableStateOf("") }
    var eventFilter by rememberSaveable { mutableStateOf(EventFilter.ALL.name) }
    // What this page lists, and the moment each row says: read as the day a countdown next
    // lands on. A yearly one stored years ago would otherwise be filtered out as past and
    // its reminder moment computed for the day it was entered on.
    val upcoming = remember(events, refreshKey) { events.upcomingOn(LocalDate.now()) }
    val shown = upcoming.filter { event ->
        val query = eventQuery.trim()
        val matchesQuery = query.isEmpty() ||
            event.title.contains(query, ignoreCase = true) ||
            event.tags.any { it.contains(query, ignoreCase = true) }
        val matchesFilter = when (eventFilter) {
            EventFilter.CUSTOM.name -> event.remindLeadMinutes != null
            EventFilter.GLOBAL.name -> event.remindLeadMinutes == null
            else -> true
        }
        matchesQuery && matchesFilter
    }
    var eventDialogId by remember { mutableStateOf<String?>(null) }
    val dayFormatter = rememberDateFormatter(R.string.date_format_month_day)
    val nextText = when {
        !settings.remind -> stringResource(R.string.notify_off_summary)
        next == null -> stringResource(R.string.notify_none)
        else -> dayFormatter.format(next.at.atZone(ZoneId.systemDefault())) + " " +
            timeText(minutesOf(next))
    }
    val nextSub = if (settings.remind && next != null) {
        val event = next.event
        val time = event.time?.let { timeText(it.hour * 60 + it.minute) }
            ?: stringResource(R.string.field_all_day)
        event.title + " · " + time
    } else {
        null
    }
    val permissionValue = stringResource(
        when {
            granted -> R.string.notify_granted
            permissionMissing -> R.string.notify_not_granted
            // The permission is there; the system's own switch is off.
            else -> R.string.notify_blocked
        }
    )
    val permissionText = stringResource(
        R.string.notify_status_pair,
        stringResource(R.string.notify_permission),
        permissionValue,
    )
    val scheduleText = if (settings.remind && next != null) {
        stringResource(
            R.string.notify_status_pair,
            stringResource(R.string.notify_scheduled),
            timeText(minutesOf(next)),
        )
    } else {
        stringResource(R.string.notify_not_scheduled)
    }
    val customGlobalLead = settings.remindLeadMinutes !in setOf(0, 60, 24 * 60)

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok ->
        if (ok) onRemind(true)
        refreshKey++
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            overline = stringResource(R.string.settings_overline),
            title = stringResource(R.string.settings_notifications),
            summary = stringResource(R.string.notify_subtitle),
        )

        Column(modifier = Modifier.padding(horizontal = Gutter)) {
            // ---------------------------------------------------------- what will happen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(PanelShape)
                    .background(scheme.primaryContainer)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(scheme.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    BellIcon(
                        size = 22.dp,
                        color = scheme.primary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.notify_next),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.75f),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = nextText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onPrimaryContainer,
                    )
                    if (nextSub != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = nextSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onPrimaryContainer.copy(alpha = 0.75f),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = settings.remind,
                    onCheckedChange = { want ->
                        when {
                            !want -> onRemind(false)
                            granted -> onRemind(true)
                            permissionMissing -> notificationPermission.launch(
                                Reminders.POST_NOTIFICATIONS
                            )
                            // Nothing this app may ask for: the switch is in the system settings,
                            // and opening it is the only way to make the reminder audible.
                            else -> Reminders.openNotificationSettings(context)
                        }
                    },
                )
            }

            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPill(text = permissionText, ok = granted)
                StatusPill(text = scheduleText, ok = scheduled)
            }

            // The two ways out of a block, right under the reading that reports it. When the
            // permission is already there, the system has nothing to fix and the page stays
            // with the two quiet status pills.
            if (!granted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { refreshKey++ }) {
                        Text(stringResource(R.string.notify_refresh))
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = {
                            if (permissionMissing) {
                                notificationPermission.launch(Reminders.POST_NOTIFICATIONS)
                            } else {
                                Reminders.openNotificationSettings(context)
                            }
                        },
                    ) {
                        Text(
                            stringResource(
                                if (permissionMissing) R.string.notify_grant
                                else R.string.notify_open_settings
                            )
                        )
                    }
                }
            }

            if (settings.remind) {
                Spacer(Modifier.height(18.dp))
                SectionLabel(stringResource(R.string.notify_section_all_day))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(scheme.surfaceContainerHigh)
                        .hairline(CardShape)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    NotifyTimeRow(
                        value = timeText(settings.remindMinutes),
                        onClick = { timeDialogOpen = true },
                    )
                    HorizontalDivider(
                        color = scheme.outlineVariant.copy(alpha = 0.7f),
                        thickness = 1.dp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.notify_advance),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LeadPill(
                            label = stringResource(R.string.notify_lead_none),
                            selected = settings.remindLeadMinutes == 0,
                            onClick = { onLead(0) },
                        )
                        LeadPill(
                            label = pluralStringResource(R.plurals.notify_lead_hours, 1, 1),
                            selected = settings.remindLeadMinutes == 60,
                            onClick = { onLead(60) },
                        )
                        LeadPill(
                            label = pluralStringResource(R.plurals.notify_lead_days, 1, 1),
                            selected = settings.remindLeadMinutes == 24 * 60,
                            onClick = { onLead(24 * 60) },
                        )
                        LeadPill(
                            label = stringResource(R.string.notify_custom),
                            selected = customGlobalLead,
                            onClick = { leadDialogOpen = true },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        // The reminder time is only consulted for countdowns that do not name a
                        // time of their own, and a row that looks universal without saying so reads
                        // as a setting that has been ignored.
                        text = stringResource(R.string.notify_time_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            // ---------------------------------------------------------- per countdown
            if (upcoming.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                SectionLabel(stringResource(R.string.notify_events_title))
                Text(
                    text = stringResource(R.string.notify_events_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = eventQuery,
                    onValueChange = { eventQuery = it },
                    placeholder = { Text(stringResource(R.string.notify_search_hint)) },
                    singleLine = true,
                    shape = FieldShape,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChoicePill(
                        label = stringResource(R.string.notify_filter_all),
                        selected = eventFilter == EventFilter.ALL.name,
                        onClick = { eventFilter = EventFilter.ALL.name },
                    )
                    ChoicePill(
                        // "Default" rather than "follow the app setting": a timed countdown
                        // that has no lead of its own is not following anything.
                        label = stringResource(R.string.notify_filter_default),
                        selected = eventFilter == EventFilter.GLOBAL.name,
                        onClick = { eventFilter = EventFilter.GLOBAL.name },
                    )
                    ChoicePill(
                        label = stringResource(R.string.notify_custom),
                        selected = eventFilter == EventFilter.CUSTOM.name,
                        onClick = { eventFilter = EventFilter.CUSTOM.name },
                    )
                }
                Spacer(Modifier.height(10.dp))

                if (shown.isEmpty()) {
                    Text(
                        text = stringResource(R.string.notify_events_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CardShape)
                            .background(scheme.surfaceContainerHigh)
                            .hairline(CardShape),
                    ) {
                        shown.forEachIndexed { index, event ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = scheme.outlineVariant.copy(alpha = 0.7f),
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )
                            }
                            EventRow(
                                event = event,
                                onClick = { eventDialogId = event.id },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            // ---------------------------------------------------------- prove it works
            OutlinedButton(
                onClick = {
                    when {
                        granted -> onTest()
                        permissionMissing -> notificationPermission.launch(
                            Reminders.POST_NOTIFICATIONS
                        )
                        else -> Reminders.openNotificationSettings(context)
                    }
                },
                shape = PillShape,
                border = BorderStroke(1.dp, scheme.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.onSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                BellIcon(
                    size = 18.dp,
                    color = scheme.onSurface,
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.notify_test))
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.notify_footnote),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            Spacer(Modifier.height(28.dp))
        }
    }

    val editing = events.firstOrNull { it.id == eventDialogId }
    if (editing != null) {
        EventLeadDialog(
            title = editing.title,
            current = editing.remindLeadMinutes,
            timed = editing.time != null,
            onPick = {
                onEventLead(editing.id, it)
                eventDialogId = null
            },
            onDismiss = { eventDialogId = null },
        )
    }
    if (leadDialogOpen) {
        LeadDialog(
            current = settings.remindLeadMinutes,
            onPick = {
                onLead(it)
                leadDialogOpen = false
            },
            onDismiss = { leadDialogOpen = false },
        )
    }

    if (timeDialogOpen) {
        TimeDialog(
            current = settings.remindMinutes,
            onPick = {
                onMinutes(it)
                timeDialogOpen = false
            },
            onDismiss = { timeDialogOpen = false },
        )
    }
}

/** One of the two status capsules under the next-reminder card. */
@Composable
private fun StatusPill(
    text: String,
    ok: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(PillShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .hairline(PillShape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (ok) {
            CheckIcon(
                size = 14.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** A soft selected capsule for the global lead presets. */
@Composable
private fun LeadPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = PillShape
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        color = if (selected) scheme.primary else scheme.onSurfaceVariant,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh)
            .then(if (selected) Modifier else Modifier.hairline(shape))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

/** The reminder time row: a clock, its two-line explanation and the chosen time. */
@Composable
private fun NotifyTimeRow(
    value: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClockIcon(
            size = 22.dp,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.notify_time),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = stringResource(R.string.notify_time_all_day),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(2.dp))
        ChevronIcon(
            pointsLeft = false,
            size = 17.dp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            strokeWidth = 1.7.dp,
        )
    }
}


/** Minutes after midnight for the instant a reminder was planned at, in local time. */
private fun minutesOf(planned: Reminders.Planned): Int {
    val local = planned.at.atZone(ZoneId.systemDefault()).toLocalTime()
    return local.hour * 60 + local.minute
}

/** "On time", or the offset written in the largest whole unit it fits. */
@Composable
private fun leadText(minutes: Int): String = when {
    minutes <= 0 -> stringResource(R.string.notify_lead_none)
    minutes % (24 * 60) == 0 -> {
        val days = minutes / (24 * 60)
        pluralStringResource(R.plurals.notify_lead_days, days, days)
    }
    minutes % 60 == 0 -> {
        val hours = minutes / 60
        pluralStringResource(R.plurals.notify_lead_hours, hours, hours)
    }
    else -> pluralStringResource(R.plurals.notify_lead_minutes, minutes, minutes)
}

/** 780 becomes `13:00`. */
private fun timeText(minutes: Int): String =
    LocalTime.of(minutes / 60, minutes % 60).format(DateTimeFormatter.ofPattern("HH:mm"))

/**
 * Picks how early the reminder arrives, in any number of minutes, hours or days.
 *
 * One number and one unit rather than a list of choices: the useful offsets are as varied as
 * the things being counted, and a menu would only ever hold the ones somebody thought of.
 */
@Composable
private fun LeadDialog(current: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    var unit by remember {
        mutableIntStateOf(
            when {
                current >= 24 * 60 && current % (24 * 60) == 0 -> 24 * 60
                current >= 60 && current % 60 == 0 -> 60
                else -> 1
            }
        )
    }
    var amount by remember { mutableStateOf((current / unit).toString()) }

    fun total(): Int = ((amount.toIntOrNull() ?: 0) * unit)
        .coerceIn(0, Reminders.MAX_LEAD_MINUTES)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.notify_lead_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { input ->
                        // Digits only: the unit pills say what the number means, so a sign or
                        // a decimal point would only make it ambiguous.
                        amount = input.filter { it.isDigit() }.take(5)
                    },
                    label = { Text(stringResource(R.string.notify_lead_amount)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to R.string.notify_lead_unit_minutes,
                        60 to R.string.notify_lead_unit_hours,
                        24 * 60 to R.string.notify_lead_unit_days,
                    ).forEach { (size, label) ->
                        ChoicePill(
                            label = stringResource(label),
                            selected = unit == size,
                            onClick = {
                                val kept = total()
                                unit = size
                                amount = (kept / size).toString()
                            },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = leadText(total()) + " · " + stringResource(R.string.notify_lead_max),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(total()) }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/**
 * Picks the time the reminder arrives.
 *
 * Half-hour steps and four presets rather than a wheel: a reminder for a countdown is set
 * once and then left alone, and a wheel is three gestures to change something most people
 * will never change twice.
 */
@Composable
private fun TimeDialog(current: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    var minutes by remember { mutableIntStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.notify_time)) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { minutes = (minutes + 1440 - 30) % 1440 }) {
                        Text("\u2212")
                    }
                    Text(
                        text = timeText(minutes),
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    TextButton(onClick = { minutes = (minutes + 30) % 1440 }) {
                        Text("+")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(8 * 60, 9 * 60, 12 * 60, 21 * 60).forEach { preset ->
                        ChoicePill(
                            label = timeText(preset),
                            selected = minutes == preset,
                            onClick = { minutes = preset },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(minutes) }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/**
 * One countdown in the reminder list: its colour, its name, the time it counts and the
 * lead it uses. Its exact moment is already known to the dialog that opens from here; the
 * row's job is to say which countdown and whether it follows the app or has its own lead.
 */
@Composable
private fun EventRow(
    event: CountdownEvent,
    onClick: () -> Unit,
) {
    val allDay = stringResource(R.string.field_all_day)
    val timeFormatter = rememberDateFormatter(R.string.time_format)
    val time = event.time?.format(timeFormatter) ?: allDay
    val tags = event.tags.joinToString(" · ")
    val meta = if (tags.isEmpty()) time else tags + " · " + time
    val custom = event.remindLeadMinutes != null
    val status = when {
        custom -> leadText(event.remindLeadMinutes)
        event.time != null -> stringResource(R.string.notify_lead_none)
        else -> stringResource(R.string.notify_follow_global)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(eventAccent(event.colorHue)),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(8.dp))
        EventStatusPill(text = status, custom = custom)
    }
}

@Composable
private fun EventStatusPill(text: String, custom: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = if (custom) FontWeight.SemiBold else FontWeight.Medium,
        color = if (custom) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        maxLines = 1,
        modifier = Modifier
            .clip(PillShape)
            .background(if (custom) scheme.primaryContainer else scheme.surfaceContainerHigh)
            .then(if (custom) Modifier else Modifier.hairline(PillShape))
            .padding(horizontal = 9.dp, vertical = 5.dp),
    )
}

/**
 * One countdown's own reminder offset.
 *
 * Two answers rather than three, and the first one says what the app setting means for this
 * countdown: an all-day one follows the app-wide lead, while one with a time of its own lands
 * on time because that lead never moves it.
 */
@Composable
private fun EventLeadDialog(
    title: String,
    current: Int?,
    timed: Boolean,
    onPick: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    var follow by remember { mutableStateOf(current == null) }
    var unit by remember {
        mutableIntStateOf(
            when {
                (current ?: 0) >= 24 * 60 && (current ?: 0) % (24 * 60) == 0 -> 24 * 60
                (current ?: 0) >= 60 && (current ?: 0) % 60 == 0 -> 60
                else -> 1
            }
        )
    }
    var amount by remember { mutableStateOf(((current ?: 0) / unit).toString()) }

    fun total(): Int = ((amount.toIntOrNull() ?: 0) * unit)
        .coerceIn(0, Reminders.MAX_LEAD_MINUTES)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill(
                        label = stringResource(
                            if (timed) R.string.notify_lead_none else R.string.notify_follow_global
                        ),
                        selected = follow,
                        onClick = { follow = true },
                    )
                    ChoicePill(
                        label = stringResource(R.string.notify_custom),
                        selected = !follow,
                        onClick = { follow = false },
                    )
                }
                if (!follow) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { input ->
                            amount = input.filter { it.isDigit() }.take(5)
                        },
                        label = { Text(stringResource(R.string.notify_lead_amount)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1 to R.string.notify_lead_unit_minutes,
                            60 to R.string.notify_lead_unit_hours,
                            24 * 60 to R.string.notify_lead_unit_days,
                        ).forEach { (size, label) ->
                            ChoicePill(
                                label = stringResource(label),
                                selected = unit == size,
                                onClick = {
                                    val kept = total()
                                    unit = size
                                    amount = (kept / size).toString()
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = leadText(total()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (follow) onPick(null) else onPick(total()) }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
/** Which countdowns the per-event list is narrowed to. */
private enum class EventFilter { ALL, CUSTOM, GLOBAL }
