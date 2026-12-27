# TickCount

[![Build](https://github.com/ZZPBY/tickcount/actions/workflows/android.yml/badge.svg)](https://github.com/ZZPBY/tickcount/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A minimal, fully offline countdown calendar for Android. Tap a day, give it a name, and
see how long is left — or how long it has been.

[Chinese](README.md)

**About 2 MB · Fully offline · No ads · No account · Open source**

<p align="center">
  <img src="docs/screenshot-home.png" width="200" alt="Home: the focus card and the countdown list" />
  <img src="docs/screenshot-calendar.png" width="200" alt="Calendar: the selected day header and that day's countdowns" />
  <img src="docs/screenshot-widgets.png" width="200" alt="Home-screen widget settings: previews of the single and list widgets" />
</p>

## Features

- **Three screens** — Home, Calendar and Settings, one tap apart at the foot of the window.
- **Focus card** — the first entry in the current order sits at the top as a hero: days left,
  name, date, lunar date and tags. It takes the first row of the list so the same countdown is
  never shown twice.
- **Countdown list** — one card each: the days set in a serif face, with the name, tags and
  date; what has gone by sits at the bottom, and the list can be narrowed to the next 7 days
  or one tag.
- **Search** — the magnifier at the top right opens a full-screen search by name, date or
  time; opening a countdown leaves the list where it was.
- **Exact minute** — a countdown is either all day, or set to a time of day.
- **Yearly repeats** — a birthday or an anniversary is set once; the list, the calendar and
  the reminders all count to the day it next comes round.
- **Pinning and sorting** — pinned entries lead the list; sort by date or by when added, and
  the choice is remembered.
- **Tags and colours** — as many tags as you like; choose a preset swatch (or a custom hue),
  and an unset colour takes the theme's colour.
- **Countdown screen** — six clock cells for years, months, days, hours, minutes and seconds,
  using the same split and dash placeholders; Pin and Edit sit at the foot, Delete is in the
  more menu at the top and asks first, and the note is still shown only here.
- **Editor** — a live preview at the top, sections for basics, marks and more options; name,
  note, tags, date, time, lunar date, colour, repeats and adding several at once all remain,
  with Save anchored at the bottom.
- **Notes** — each countdown can carry a note, shown only on its own detail page; the list,
  the calendar, the widgets and the search never show it.
- **Calendar** — an accent ring marks today, a filled circle marks the selection and
  event-coloured dots sit under the days; the day header shows the weekday, lunar date and
  days left, Add follows the date, and the magnifier opens the shared search.
- **Long-press a card** — pin, edit or delete it, with a confirmation before a delete.
- **Adding several at once** — give a gap and a count, and a run of countdowns is added
  together.
- **Home-screen widgets** — a single countdown ticking to the second, either following the
  next countdown by itself or picking any of them from a list, plus a list of what is
  coming; Settings shows a Compose preview of both shapes, and the panel can be light, dark
  or follow the system.
- **Notifications** — the next reminder and its switch at the top; two status capsules for
  permission and scheduling; the all-day reminder time and lead presets (on time, 1 hour,
  1 day, custom); per-countdown rows carry their state, and a test notification is available.
- **Lunar dates** — pick a day on the lunar calendar (1900–2100, leap months included).
- **Appearance** — a live preview, six theme cards, an always-visible custom hue strip and
  the surface levels; the theme runs through the app while the widget panels stay separate.
- **Settings** — a preview of the current theme, and each row says its value (notification
  time, theme, widget styles, countdown count, version), with soft tinted icon tiles.
- **Empty state** — an illustration, the first-countdown call to action, a way to pick a day
  from the calendar, and the offline / zero-permission / no-ads promise.
- **Data management** — a summary of what is on this device; export is the primary action,
  import and .ics are the others, and the privacy note closes the page.
- **Bilingual** — follows the system language, or pick one under Settings.
- **Backup and restore** — everything to a file and back, with optional AES-256-GCM; also
  .ics for a system calendar.
- **Changelog and About** — both readable in the app.
- **Large fonts** — grows with the system font scale instead of squeezing the text.
- **No permissions unless you ask for reminders, no network, no analytics.**

## Adding several at once

The name, the note, the tags, the colour and the time of day are answered once. Switch on
“Add several at once” in the new-countdown screen and two numbers are all that is left:

- **Days between** — how far apart neighbouring entries are, from 1 to 3650 days.
- **How many** — how many more of the same countdown to add, from 1 to 100.

The date chosen above is **added as well**, and every entry after it is that many days later
than the one before. So creating “Raid night” on 14 October with a gap of 2 and a count of 3
leaves the 14th, the 16th, the 18th and the 20th in the list: four in all.

Whatever the time field says is carried by every entry in the run — all day stays all day,
and 09:30 stays 09:30; the note is carried the same way. They count as one batch, so
ordering by when they were added keeps them together, reading forwards by date. Each is an
ordinary countdown afterwards, to edit or delete on its own.

## How the countdown reads

The target is **00:00 local time on the chosen date**, or the exact time of day it is set
to. A yearly countdown takes the day it next comes round, so once this year's day has gone
by the target becomes the same day next year, and a 29 February date falls on the 28th in
the years that have no 29th. Once that moment has passed, the same arithmetic runs
backwards, and the label changes from “Time left” to “Time since”; on the target day itself
it reads “Elapsed today”.

The list follows that moment too: a countdown with a time of day moves under “Past” as soon
as the time has been reached, even on the day itself, while an all-day countdown stays under
“Coming up” until its day is over.

Leading fields that have not started counting yet are filled with dashes, so you can see at
a glance how far off a date is:

| Time left | Shown as |
|---|---|
| 4 months, 11 days, 6 hours, 30 minutes and 15 seconds | `----y 04mo 11d 06h 30m 15s` |
| 2 days and 30 seconds | `----y --mo 02d 00h 00m 30s` |
| 3 years, 4 months, 11 days, 6 hours, 30 minutes and 15 seconds | `0003y 04mo 11d 06h 30m 15s` |

The detail screen lays the same six fields out as six cells: a leading cell that is still all
zeros shows a single “—”, and the cells after it keep their zero padding. The full six-part
line above (with the four-character year) stays in the accessibility description, so a screen
reader still gets the whole countdown.

Years, months and days are counted on the calendar, while hours, minutes and seconds are
counted as elapsed time, so the day the clocks change for daylight saving still counts as a
whole day even if it is actually 23 or 25 hours long.

## Home-screen widget

Long-press an empty spot on the home screen → Widgets: there are three to choose from,
because the single countdown comes in two kinds.

**TickCount · Single countdown (automatic)** — nothing to pick: it shows whichever countdown
is nearest ahead and moves on by itself once that day has passed. It starts at 4×2 and
rearranges itself as you drag: made short and wide, it becomes one row of name, days and
clock; made larger, it adds the target date and splits the days into “1 year 1 month 4
days”. Tapping it opens the countdown on screen.

**TickCount · Single countdown (manual)** — pick a countdown while placing it; afterwards the
⇄ in the corner opens a page that lists them all, and any of them can be chosen — no
stepping through in order. Tapping anywhere else opens the one on screen. Its layout and
time display are the same as the automatic one. Turn **Manual switching** off under
Settings → Home-screen widgets and the ⇄ disappears; tapping the widget still opens the
countdown it shows, it just cannot be changed from there.

**TickCount · Countdown list** — nothing to pick: it lists what is coming next on its own,
nearest first, one per row, and tapping a row opens that countdown. A countdown that names
a time says so after the days — “Today 09:30”. The default 4×2 holds three rows; a taller
widget holds up to four, and the rows share the height between them; with nothing coming up
it says so.

Both single widgets count a timed countdown to its moment and say so — on the date line, or
after the days in the layouts that have no date line — so the widget and the countdown
screen agree. The seconds are driven by the system itself, without waking the app.

All three take their panel from **Home-screen widgets** under Settings: light, dark, or
whatever the system is using. The list can also be given a smaller or larger text size; the
single widgets keep their own, because they already fill their cells with the largest text
that fits. The same page holds **Manual switching**, and a small preview at the top shows the
single and list widgets; changing the panel, the list's text size or manual switching updates
it at once.

All of them redraw themselves at the turn of the day, when a countdown's moment arrives,
after a reboot, and after the clock or the time zone is changed, so there is no need to
remove and re-add them.

**None of the three asks for a permission.**

## Download

APKs are published in [Releases](../../releases/latest), and any successful build can
also be downloaded from the **Actions** tab. What changed in each version is in
[`更新日志.txt`](更新日志.txt).

## Building

You need:

- JDK 17
- Android SDK Platform 37 and Build Tools 36.0.0
- the SDK path in `local.properties`, or `ANDROID_HOME` exported

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleRelease     # APK -> app/build/outputs/apk/release/
```

On Windows, use `gradlew.bat`.

## Built with

| | |
|---|---|
| Language | Kotlin 2.4.20 |
| UI | Jetpack Compose + Material 3 (Compose BOM 2026.09.00) |
| Build | AGP 9.4.1, Gradle 9.6.0, with all versions in `gradle/libs.versions.toml` |
| SDK | compileSdk 37, targetSdk 36, minSdk 27 |
| Storage | a small JSON document in `SharedPreferences` |
| Dependencies | at runtime, AndroidX and Compose only |

`minSdk` is 27. `java.time` arrived in API 26 and the theme's `windowLightNavigationBar`
in 27, so the project needs neither `coreLibraryDesugaring` nor any compatibility shim,
and the theme does not have to be split in two by version.

## Project layout

```
app/src/main/java/io/github/zzpby/tickcount/
├── MainActivity.kt              edge-to-edge host + the app theme, system-bar icon colours included
├── data/                        the model and how it is stored
│   ├── CountdownEvent.kt        the model: id / date / time / note / tags / colour / pinned
│   ├── EventCodec.kt            reading and writing the records as JSON, migrations included
│   ├── EventStore.kt            keeping that document in SharedPreferences
│   ├── SettingsStore.kt         the stored theme, sort order, language and widget appearance
│   ├── Backup.kt                the backup file's shape, and the outcome of an import
│   └── BackupCrypto.kt          password encryption for a backup (PBKDF2 + AES-GCM)
├── domain/                      pure logic, covered by unit tests
│   ├── Countdown.kt             the y/mo/d/h/m/s split and the dash placeholder
│   ├── BatchAdd.kt              adding several at once: one countdown spread over a gap
│   ├── CalendarMath.kt          building the month grid
│   ├── CountdownList.kt         ordering, sections and day distance
│   ├── Search.kt                what the search box looks at, and what counts as a match
│   ├── Changelog.kt             splitting the changelog into versions
│   ├── Readme.kt                pulling the introduction's sections out of the README
│   ├── Ics.kt                   the .ics export: the countdowns as a calendar file
│   ├── Lunar.kt                 the lunar table, and both directions of the conversion
│   ├── WidgetCountdown.kt       the widget's day split, shape rules and list picking
│   └── WidgetSelection.kt       what one widget shows: automatic follow and switch order
└── ui/
    ├── MainViewModel.kt         the state, and the process's only clock
    ├── TickCountApp.kt          the root: switching between the three screens, back, dialogs
    ├── AppDestinations.kt       the three buttons, and every screen the app can show
    ├── AppBottomBar.kt          the bar at the foot: a floating card with the three buttons
    ├── SettingsScreen.kt        Settings: a theme preview, rows with their state, language
    ├── AppTitleBar.kt           the back bar: circular back, short label and action slot
    ├── HomeScreen.kt            the focus card, filters, countdown list and empty state
    ├── CalendarScreen.kt        the month grid, the chosen day's date / lunar line / Add
    ├── EventCard.kt             the countdown card, shared by both lists
    ├── SortButton.kt            the sort pill: the current order on it, tap to change
    ├── SearchField.kt           the search box and its scope control
    ├── SearchScreen.kt          the full-screen search overlay
    ├── DateOverline.kt          the date and lunar line over a tab root
    ├── EventDetailScreen.kt     six clock cells, note, date / time / repeats, pin and edit
    ├── EventEditorScreen.kt     new or edit (a whole screen): live preview, grouped form,
    │                            Save anchored at the bottom
    ├── DeleteConfirmDialog.kt   the confirmation before a delete
    ├── AppearanceScreen.kt      live preview, six themes, always-visible hue, surface levels
    ├── WidgetSettingsScreen.kt  a Compose widget preview, panel, list size, manual switching
    ├── NotificationsScreen.kt   next reminder, status capsules, lead presets, per-countdown state
    ├── DataScreen.kt            local summary, export / import / .ics, and privacy
    ├── ChangelogScreen.kt       the changelog, taken from `更新日志.txt` in the repository
    ├── ProjectIntroScreen.kt    the introduction, taken from this file
    ├── calendar/                the hand-drawn month grid and the month picker
    ├── components/              shared controls, Canvas icons, the hue strip, Markdown and localised formats
    │   ├── ScreenHeader.kt      a tab root's overline, title, summary and actions
    │   ├── EmptyIllustration.kt the empty-state drawing
    │   ├── LineIcons.kt         the second set of hand-drawn line icons (bell, clock, moon…)
    │   └── Controls.kt          the circular icon button
    ├── notify/                  reminders: scheduling the inexact alarm, the receiver, and the
    │                            restart that puts it back
    ├── widget/                  the three home-screen widgets: drawing, receivers and the picker page
    └── theme/                   the palettes, the type scale, and the shared shape and spacing tokens
```

The countdown arithmetic, list ordering, search matching, the widget's day split and what
its list picks, changelog parsing, backup encoding and decoding, and encryption, README
section extraction and the Markdown parser are all covered by the unit tests in
`app/src/test/`, along with month lengths, leap days, year boundaries, both daylight-saving
changes, and the “today is not past” boundary that is so easy to get wrong by a day.

## App icon

![icon preview](.tools/图标生成/icon-preview.png)

Vector XML cannot draw Chinese characters, so the launcher's lettering is rasterised by
[`.tools/图标生成/IconGen.java`](.tools/图标生成/IconGen.java): it loads Microsoft YaHei,
scales the characters to land exactly inside the 66dp safe circle of an Android adaptive
icon, and writes a PNG into `res/drawable-xxxhdpi/`.

```bash
java .tools/图标生成/IconGen.java app/src/main/res/drawable-xxxhdpi/ic_launcher_foreground.png
```

## Privacy

TickCount stores one list of countdowns — date, name, note, time, tags, colour, pin and when
it was added — in its own private `SharedPreferences` file, with nothing else in it. The
colour belongs to each countdown and is used to tell them apart in the calendar and the
list. The home-screen widget keeps a second file, `tickcount_widgets`, recording only which
countdown a manual widget shows; the theme, sort order, language and the widgets'
appearance live in `tickcount_settings`. All three sit in the app's private directory, and none of them
leaves the device on its own.

A backup exported from Backup & data goes wherever you choose to put it, encrypted or not,
as you decide; the app has no way to send it anywhere.
The app declares no permissions by default, makes no network requests, and contains no
analytics or advertising. The one exception is the optional on-the-day reminder, which uses
`POST_NOTIFICATIONS` (Android 13 and up) and `RECEIVE_BOOT_COMPLETED`; the notification
permission is asked for when the switch is turned on, and goes away when it is turned off.
There is a link to this repository on the settings page, under the row that opens the
introduction; tapping Open sends the address to the browser, because TickCount has no network
ability of its own and no `INTERNET` permission. The stored data leaves the device only if
Android's own cloud backup is on, which is what `res/xml/backup_rules.xml` decides.

## Licence

[MIT](LICENSE).
