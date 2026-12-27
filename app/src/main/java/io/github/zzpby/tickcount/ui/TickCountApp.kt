package io.github.zzpby.tickcount.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.AppLanguage
import io.github.zzpby.tickcount.data.CountdownEvent
import io.github.zzpby.tickcount.domain.SearchScope
import io.github.zzpby.tickcount.domain.SortOrder
import io.github.zzpby.tickcount.notify.Reminders
import io.github.zzpby.tickcount.domain.countdownList
import io.github.zzpby.tickcount.domain.resolvedOn
import io.github.zzpby.tickcount.ui.calendar.MonthYearPickerDialog
import io.github.zzpby.tickcount.ui.components.MoreIcon
import io.github.zzpby.tickcount.ui.components.RoundIconButton
import io.github.zzpby.tickcount.ui.components.rememberDateFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.time.LocalDate

/** Sentinel for "no day chosen", which is not a valid epoch day. */
private const val NO_DAY = Long.MIN_VALUE

/**
 * The whole app: one screen at a time, a drawer that slides in over them, and the
 * dialogs that belong to whichever screen raised them.
 *
 * Navigation is a single piece of state rather than a navigation library. There is
 * exactly one level of it — a screen, plus optionally one countdown opened from a
 * list — so a back stack would be more machinery than the thing it models.
 */
@Composable
fun TickCountApp(
    viewModel: MainViewModel = viewModel(),
    /** Countdowns something outside the app asked to open — a home-screen widget, today. */
    openRequests: Flow<String> = emptyFlow(),
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()
    val visibleMonth by viewModel.visibleMonth.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val showGuide by viewModel.showGuide.collectAsStateWithLifecycle()

    var screenName by rememberSaveable { mutableStateOf(AppScreen.HOME.name) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var monthPickerOpen by rememberSaveable { mutableStateOf(false) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var calendarEpochDay by rememberSaveable { mutableLongStateOf(NO_DAY) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var languageOpen by rememberSaveable { mutableStateOf(false) }
    var actionsForId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailMoreOpen by rememberSaveable { mutableStateOf(false) }

    // The batch the editor handed over, waiting on one more question before it is added.
    // Held here rather than in the editor because the editor closes first: the confirmation
    // is the next question, and two dialogs stacked would bury the name being confirmed.
    // Not `rememberSaveable`: the list is what the question is about, and a process death
    // with the question on screen is a question worth asking again from the start.
    var pendingBatch by remember { mutableStateOf<List<CountdownEvent>?>(null) }

    // Held here rather than in the screen so that opening a countdown and coming back
    // leaves the search as it was. Home and Calendar now share one global search overlay.
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchScopeName by rememberSaveable { mutableStateOf(SearchScope.NAME.name) }

    val searchScope = remember(searchScopeName) { searchScopeName.toScope() }

    // The editor is described by what it was opened for, not by a copy of the
    // countdown: an id for an existing one, or a day for a new one.
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editorIsNew by rememberSaveable { mutableStateOf(false) }
    var editorId by rememberSaveable { mutableStateOf("") }
    var editorNewOn by rememberSaveable { mutableLongStateOf(0L) }

    val screen = remember(screenName) {
        runCatching { AppScreen.valueOf(screenName) }.getOrDefault(AppScreen.HOME)
    }
    val today = now.toLocalDate()
    // A yearly countdown's stored date is the day it was entered on; the screens place it
    // on the day it next comes round. Resolved here once for the whole screen rather than
    // in each list that reads this map.
    val byDate = remember(events, today) { events.resolvedOn(today).groupBy { it.date } }
    val detailEvent = viewModel.event(detailId)?.resolvedOn(today)
    // With nothing selected, the calendar opens on today so the day header and its list are
    // there straight away. Tapping another day then stores that choice as before.
    val calendarDate = calendarEpochDay.takeIf { it != NO_DAY }?.let(LocalDate::ofEpochDay)
        ?: today
    val tagCount = remember(events) { events.flatMap { it.tags }.distinct().size }
    val yearlyCount = events.count { it.repeatsYearly }

    // A new countdown's id is random, so it has to be minted once per editing
    // session rather than on every recomposition.
    val editorEvent = remember(editorOpen, editorIsNew, editorId, editorNewOn) {
        when {
            !editorOpen -> null
            editorIsNew -> viewModel.draftEvent(LocalDate.ofEpochDay(editorNewOn))
            // Resolved so that editing a yearly countdown starts from the date it is
            // actually counting to; saving keeps the same month and day.
            else -> viewModel.event(editorId)?.resolvedOn(today)
        }
    }

    fun startNewEvent(date: LocalDate) {
        editorIsNew = true
        editorNewOn = date.toEpochDay()
        editorId = ""
        editorOpen = true
    }

    fun startEditEvent(id: String) {
        editorIsNew = false
        editorId = id
        editorOpen = true
    }

    // A widget names the countdown it is showing, and tapping it asks for that one.
    // Collected rather than read once, so tapping the same widget twice opens it twice.
    // A request for a countdown that has since been deleted is simply dropped.
    LaunchedEffect(Unit) {
        openRequests.collect { id ->
            if (viewModel.event(id) != null) {
                screenName = AppScreen.HOME.name
                searchOpen = false
                detailId = id
            }
        }
    }

    // Enabled while there is anywhere to go back to; disabled lets the system have
    // the press, which is what closes the app from the home screen. Each press goes
    // up exactly one level: out of a dialog-like screen first, then from a settings screen
    // to the settings list, then home from any of the three.
    BackHandler(
        enabled = editorOpen || detailId != null || searchOpen || screen != AppScreen.HOME
    ) {
        when {
            editorOpen -> editorOpen = false
            detailId != null -> detailId = null
            searchOpen -> searchOpen = false
            screen.isUnderSettings -> screenName = AppScreen.SETTINGS.name
            else -> screenName = AppScreen.HOME.name
        }
    }

    val uriHandler = LocalUriHandler.current
    val linkUrl = stringResource(R.string.about_link_url)

    Scaffold(
        topBar = {
            // Home, Calendar and Settings set their names large in the content, and the
            // search overlay draws its own way back. A bar there would be an empty strip.
            val contentOwnsTheTop = !editorOpen && detailEvent == null &&
                (searchOpen || screen == AppScreen.HOME ||
                    screen == AppScreen.CALENDAR || screen == AppScreen.SETTINGS)
            if (contentOwnsTheTop) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                            )
                        )
                )
            } else {
                AppTitleBar(
                    title = when {
                        editorOpen -> null
                        detailEvent != null -> stringResource(R.string.detail_title)
                        // These set their own name large in the content too.
                        screen == AppScreen.REMINDERS ||
                            screen == AppScreen.APPEARANCE ||
                            screen == AppScreen.WIDGETS ||
                            screen == AppScreen.DATA -> null
                        else -> stringResource(screen.labelRes)
                    },
                    // The editor and a countdown's own page are steps into something, and the
                    // screens under Settings are one level down from the list they were opened
                    // from. The three tabs have nothing above them: the bar at the foot of the
                    // window is where you go from one to another.
                    navigation = if (detailEvent != null || editorOpen || screen.isUnderSettings) {
                        TitleBarNavigation.BACK
                    } else {
                        TitleBarNavigation.NONE
                    },
                    onNavigate = {
                        when {
                            editorOpen -> editorOpen = false
                            detailEvent != null -> detailId = null
                            else -> screenName = AppScreen.SETTINGS.name
                        }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp),
                ) {
                    when {
                        // The editor saves from its bottom bar; delete is the one thing
                        // that belongs at the top, and only for a countdown that exists.
                        editorOpen -> {
                            val editing = editorEvent
                            if (!editorIsNew && editing != null) {
                                TextButton(
                                    onClick = {
                                        editorOpen = false
                                        pendingDeleteId = editing.id
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_delete),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }

                        detailEvent != null -> Box {
                            RoundIconButton(
                                onClick = { detailMoreOpen = true },
                                contentDescription = stringResource(R.string.action_more),
                                visualSize = 38.dp,
                            ) {
                                MoreIcon(
                                    size = 19.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            DropdownMenu(
                                expanded = detailMoreOpen,
                                onDismissRequest = { detailMoreOpen = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_delete)) },
                                    onClick = {
                                        detailMoreOpen = false
                                        pendingDeleteId = detailEvent.id
                                    },
                                )
                            }
                        }

                        else -> Unit
                    }
                }
            }
        },
        bottomBar = {
            // The editor and a countdown's own page are opened from a tab and closed
            // again, so the bar stays out of their way; every other screen is one of the
            // three, and the bar is how you leave it.
            if (!editorOpen && detailEvent == null && !searchOpen) {
                AppBottomBar(
                    current = screen.tab,
                    onSelect = { tab ->
                        screenName = when (tab) {
                            AppTab.HOME -> AppScreen.HOME.name
                            AppTab.CALENDAR -> AppScreen.CALENDAR.name
                            AppTab.SETTINGS -> AppScreen.SETTINGS.name
                        }
                    },
                )
            }
        },
    ) { insets ->
        Box(modifier = Modifier.padding(insets)) {
            when {
                // The editor is a screen of its own, with the screen's own title bar
                // above it. It was a dialog until the batch section made it taller than a
                // dialog can be: a dialog is sized by its content, so the fields that
                // appeared and disappeared inside it resized the window, which re-measured
                // the content, and the two chased each other every frame.
                // The countdown the editor was opened for can be gone — a backup restored
                // under it, say — in which case there is nothing to edit and the screen
                // underneath is the honest thing to show.
                editorOpen && editorEvent != null -> EventEditorScreen(
                    initial = editorEvent,
                    isNew = editorIsNew,
                    now = now,
                    onSave = { edited ->
                        viewModel.saveEvent(edited)
                        editorOpen = false
                    },
                    onSaveMany = { batch ->
                        editorOpen = false
                        pendingBatch = batch
                    },
                )

                detailEvent != null -> EventDetailScreen(
                    event = detailEvent,
                    now = now,
                    onTogglePin = { viewModel.togglePin(detailEvent.id) },
                    onEdit = { startEditEvent(detailEvent.id) },
                )

                searchOpen -> SearchScreen(
                    entries = countdownList(events, today, settings.sortOrder, now),
                    today = today,
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    scope = searchScope,
                    onScopeChange = { searchScopeName = it.name },
                    onBack = { searchOpen = false },
                    onOpen = {
                        searchOpen = false
                        detailId = it
                    },
                    onLongPress = { actionsForId = it },
                )

                screen == AppScreen.HOME -> HomeScreen(
                    entries = countdownList(events, today, settings.sortOrder, now),
                    today = today,
                    onAdd = { startNewEvent(today) },
                    onSearch = { searchOpen = true },
                    onOpenCalendar = {
                        calendarEpochDay = today.toEpochDay()
                        viewModel.goToToday()
                        screenName = AppScreen.CALENDAR.name
                    },
                    sortOrder = settings.sortOrder,
                    onSortChange = viewModel::chooseSortOrder,
                    onOpen = { detailId = it },
                    onLongPress = { actionsForId = it },
                )

                screen == AppScreen.CALENDAR -> CalendarScreen(
                    month = visibleMonth,
                    today = today,
                    now = now,
                    selectedDate = calendarDate,
                    eventsByDate = byDate,
                    sortOrder = settings.sortOrder,
                    onSelectDate = { calendarEpochDay = it.toEpochDay() },
                    onStepMonth = viewModel::stepMonth,
                    onMonthClick = { monthPickerOpen = true },
                    onToday = viewModel::goToToday,
                    onAddDate = { startNewEvent(it) },
                    onSearch = { searchOpen = true },
                    onOpenEvent = { detailId = it },
                    onLongPressEvent = { actionsForId = it },
                )

                screen == AppScreen.SETTINGS -> SettingsScreen(
                    settings = settings,
                    eventCount = events.size,
                    onOpen = { screenName = it.name },
                    // A dialog rather than a row of its own: it is one choice, and
                    // rebuilding the activity would take a second screen with it.
                    onLanguage = { languageOpen = true },
                    // The link is the one thing here that leaves the app, and it is
                    // handed to the browser: TickCount has no INTERNET permission of
                    // its own.
                    onOpenLink = { runCatching { uriHandler.openUri(linkUrl) } },
                )

                screen == AppScreen.REMINDERS -> NotificationsScreen(
                    settings = settings,
                    next = Reminders.planned(
                        events,
                        settings.remindMinutes,
                        settings.remindLeadMinutes,
                    ),
                    onRemind = viewModel::chooseRemind,
                    onMinutes = viewModel::chooseRemindMinutes,
                    onLead = viewModel::chooseRemindLead,
                    onEventLead = viewModel::chooseEventLead,
                    events = events,
                    onTest = viewModel::sendTestNotification,
                )

                screen == AppScreen.APPEARANCE -> AppearanceScreen(
                    settings = settings,
                    onPreset = viewModel::chooseTheme,
                    onCustomHue = viewModel::chooseCustomHue,
                )

                screen == AppScreen.WIDGETS -> WidgetSettingsScreen(
                    settings = settings,
                    onPanel = viewModel::chooseWidgetPanel,
                    onTextSize = viewModel::chooseWidgetTextSize,
                    onManualSwitch = viewModel::chooseWidgetManualSwitch,
                )

                screen == AppScreen.DATA -> DataScreen(
                    onExport = viewModel::exportBackup,
                    onRead = viewModel::readBackup,
                    onApply = viewModel::applyBackup,
                    onExportIcs = viewModel::exportIcs,
                    eventCount = events.size,
                    tagCount = tagCount,
                    yearlyCount = yearlyCount,
                )

                screen == AppScreen.CHANGELOG -> ChangelogScreen()

                else -> ProjectIntroScreen()
            }
        }
    }

    if (monthPickerOpen) {
        MonthYearPickerDialog(
            initial = visibleMonth,
            onSelect = { picked ->
                viewModel.showMonth(picked)
                monthPickerOpen = false
            },
            onDismiss = { monthPickerOpen = false },
        )
    }

    if (languageOpen) {
        LanguageDialog(
            current = settings.language,
            onPick = {
                languageOpen = false
                // Changing this rebuilds the activity, so nothing after it in this
                // composition is guaranteed to run against the old resources.
                viewModel.chooseLanguage(it)
            },
            onDismiss = { languageOpen = false },
        )
    }

    // The batch as it will be: how many countdowns, and the day the last one lands on.
    pendingBatch?.let { batch ->
        val lastDate = batch.lastOrNull()?.date
        if (lastDate != null) {
            BatchConfirmDialog(
                count = batch.size,
                lastDate = lastDate,
                onConfirm = {
                    viewModel.saveEvents(batch)
                    pendingBatch = null
                },
                onDismiss = { pendingBatch = null },
            )
        }
    }

    // Only rendered while the countdown still exists, so one that has already gone
    // — deleted from another path, say — cannot raise a dialog about itself.
    val pendingDeleteName = viewModel.event(pendingDeleteId)?.title

    if (pendingDeleteId != null && pendingDeleteName != null) {
        DeleteConfirmDialog(
            name = pendingDeleteName,
            onConfirm = {
                val removed = pendingDeleteId
                viewModel.removeEvent(removed!!)
                if (detailId == removed) detailId = null
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null },
        )
    }

    // Read once, on the first launch after installing: three sentences about where things
    // are, and then never again.
    if (showGuide) {
        GuideDialog(onDismiss = viewModel::dismissGuide)
    }

    val actionsEvent = viewModel.event(actionsForId)

    if (actionsEvent != null) {
        EventActionsDialog(
            name = actionsEvent.title,
            pinned = actionsEvent.pinned,
            onPin = {
                viewModel.togglePin(actionsEvent.id)
                actionsForId = null
            },
            onEdit = {
                actionsForId = null
                startEditEvent(actionsEvent.id)
            },
            // The dialog closes first for the same reason the editor's does: the
            // confirmation is the next question, and stacking two would bury the name.
            onDelete = {
                actionsForId = null
                pendingDeleteId = actionsEvent.id
            },
            onDismiss = { actionsForId = null },
        )
    }
}

/**
 * What a long press on a card offers.
 *
 * The three things that used to need the countdown's own screen: pin it, change it, or
 * do away with it. Opening a countdown to pin it was a step that existed only because
 * there was nowhere else to put the switch.
 */
@Composable
private fun EventActionsDialog(
    name: String,
    pinned: Boolean,
    onPin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(name) },
        text = {
            Column {
                ActionRow(
                    label = stringResource(
                        if (pinned) R.string.action_unpin else R.string.field_pinned
                    ),
                    onClick = onPin,
                )
                ActionRow(label = stringResource(R.string.action_edit), onClick = onEdit)
                ActionRow(label = stringResource(R.string.action_delete), onClick = onDelete)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/**
 * The first-run card: where the buttons are, and nothing else.
 *
 * A dialog rather than coach marks over the controls: the screen it would point at is behind
 * this one, and a card that can be read in one go needs no arrows to follow.
 */
@Composable
private fun GuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.guide_title)) },
        text = {
            Text(
                text = stringResource(R.string.guide_body),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.guide_ok)) }
        },
    )
}

/**
 * The one question a batch add asks before it adds anything.
 *
 * It leads with the two things that make a batch a batch rather than a single countdown:
 * how many are about to appear, and the day the last of them lands on. Both are read off the
 * list that will be saved rather than off the two fields that produced it, so the answer
 * cannot describe something other than what the button does.
 *
 * The count is the whole batch, the countdown that was filled in included — that is what the
 * list will hold after this, and it is the number someone is agreeing to.
 */
@Composable
private fun BatchConfirmDialog(
    count: Int,
    lastDate: LocalDate,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dateFormatter = rememberDateFormatter(R.string.date_format_full)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_batch_title)) },
        text = {
            Text(
                text = pluralStringResource(
                    R.plurals.dialog_batch_message,
                    count,
                    count,
                    lastDate.format(dateFormatter),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_add)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/** One of those actions: a whole row is the target, not just the word in it. */
@Composable
private fun ActionRow(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
    )
}

private fun String.toScope(): SearchScope =
    runCatching { SearchScope.valueOf(this) }.getOrDefault(SearchScope.NAME)

/**
 * Which language the interface is in.
 *
 * Each option is named in its own language rather than in the current one, which is the
 * only way the choice makes sense to someone who cannot read the language they are
 * currently stuck in.
 */
@Composable
private fun LanguageDialog(
    current: AppLanguage,
    onPick: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_language)) },
        text = {
            Column {
                AppLanguage.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(option) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option == current,
                            onClick = { onPick(option) },
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(option.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
