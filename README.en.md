# TickCount

[![Build](https://github.com/ZZPBY/tickcount/actions/workflows/android.yml/badge.svg)](https://github.com/ZZPBY/tickcount/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A minimal, fully offline countdown calendar for Android. Tap a day, give it a name, and
see how long is left — or how long it has been.

[Chinese](README.md)

**About 2 MB · Fully offline · No ads · No account · Open source**

<p align="center">
  <img src="docs/screenshot-home.png" width="200" alt="Home: days left for each countdown, the past below" />
  <img src="docs/screenshot-calendar.png" width="200" alt="The calendar and that day's countdowns" />
  <img src="docs/screenshot-widgets.png" width="240" alt="The three home-screen widgets: single (automatic and manual) and the list" />
</p>

## Features

- **Three screens** — Home, Calendar and Settings, one tap apart at the foot of the window.
- **Countdown list** — one card each: the days left set large, with the name, tags and date;
  what has gone by sits at the bottom.
- **Exact minute** — a countdown is either all day, or set to a time of day.
- **Yearly repeats** — a birthday or an anniversary is set once; the list, the calendar and
  the reminders all count to the day it next comes round.
- **Pinning and sorting** — pinned entries lead the list; sort by date or by when added, and
  the choice is remembered.
- **Search and filters** — by name, date or time, or narrow the list to the next 7 days or
  one tag.
- **Tags and colours** — as many tags as you like, and a colour mixed on a hue strip; unset,
  it takes the theme's colour.
- **Countdown screen** — the full years-to-seconds breakdown, plus the pin switch, date, time,
  note and tags.
- **Notes** — each countdown can carry a note, shown only on its own detail page; the list,
  the calendar, the widgets and the search never show it.
- **Calendar** — up to three dots on a busy day; tap a day to list its countdowns, tap the
  month title to jump months.
- **Long-press a card** — pin, edit or delete it, with a confirmation before a delete.
- **Adding several at once** — give a gap and a count, and a run of countdowns is added
  together.
- **Home-screen widgets** — a single countdown ticking to the second, either following the
  next countdown by itself or picking any of them from a list, plus a list of what is
  coming; all fit their size, with a light, dark or system panel.
- **Notifications** — the reminder time and the lead apply to all-day countdowns only, and any
  single countdown can set a lead of its own; a test notification is one tap away.
- **Lunar dates** — pick a day on the lunar calendar (1900–2100, leap months included).
- **Appearance** — large rounded cards with a hairline outline, the day count far larger than
  the rest; six themes or a hue of your own.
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

Leading fields that have not started counting yet are filled with dashes, so you can see at
a glance how far off a date is:

| Time left | Shown as |
|---|---|
| 4 months, 11 days, 6 hours, 30 minutes and 15 seconds | `----y 04mo 11d 06h 30m 15s` |
| 2 days and 30 seconds | `----y --mo 02d 00h 00m 30s` |
| 3 years, 4 months, 11 days, 6 hours, 30 minutes and 15 seconds | `0003y 04mo 11d 06h 30m 15s` |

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
that fits. The same page holds **Manual switching**.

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
    ├── SettingsScreen.kt        Settings: the grouped rows, language and backup among them
    ├── AppTitleBar.kt           the title bar: back, name, action slot
    ├── HomeScreen.kt            the countdown list
    ├── CalendarScreen.kt        the month grid, and the chosen day's countdowns
    ├── EventCard.kt             the countdown card, shared by both lists
    ├── SortButton.kt            the sort pill: choosing how a list is ordered
    ├── SearchField.kt           the search box and its scope control
    ├── EventDetailScreen.kt     one countdown's own screen
    ├── EventEditorScreen.kt     new or edit (a whole screen): name, note, tags, date, time,
    │                            colour, and adding several at once
    ├── DeleteConfirmDialog.kt   the confirmation before a delete
    ├── AppearanceScreen.kt      appearance: the theme, the hue strip, and the surface levels
    ├── WidgetSettingsScreen.kt  the two home-screen widgets: their panel, and the list's text size
    ├── NotificationsScreen.kt   notifications: the reminder, a lead per countdown, and a test
    ├── DataScreen.kt            data management: export, import, the optional encryption, and
    │                            the .ics export
    ├── ChangelogScreen.kt       the changelog, taken from `更新日志.txt` in the repository
    ├── ProjectIntroScreen.kt    the introduction, taken from this file
    ├── calendar/                the hand-drawn month grid and the month picker
    ├── components/              the choice pills, Canvas icons (the search one too), the hue strip, the Markdown renderer, localised formats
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
