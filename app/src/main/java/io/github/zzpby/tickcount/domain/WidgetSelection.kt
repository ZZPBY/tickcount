package io.github.zzpby.tickcount.domain

import io.github.zzpby.tickcount.data.CountdownEvent
import java.time.LocalDate

/**
 * The binding value that means "show whichever countdown is next, and move on by itself".
 *
 * It lives in the same preference slot as a countdown's id, because a widget has only one
 * thing to remember. It is written with an `@` so it can never collide with an id — every
 * id this app mints is a UUID — and the value is only ever compared, never looked up.
 */
const val AUTO_WIDGET_BINDING = "@auto"

/** Countdowns nearest first, with the ones already behind after them, most recent first. */
private val CHRONOLOGICAL = compareBy<CountdownEvent>(
    { it.epochDay },
    { it.time },
    { it.title },
)

/**
 * Everything a single widget can switch through, in the order the switch walks it.
 *
 * The order is what a home screen means by "next": the countdown that is soonest ahead, then
 * the one after it, and only once nothing is ahead does it fall back to the ones that have
 * already gone by — those from the most recent backwards. The config screen uses this same
 * order, so the countdown at the top of the picker is the one an automatic widget draws.
 *
 * A yearly countdown is resolved to the day it next comes round before the list is split:
 * its stored date may be years behind us, which would otherwise file a birthday among the
 * past.
 */
fun widgetSwitchOrder(events: List<CountdownEvent>, today: LocalDate): List<CountdownEvent> {
    val sorted = events.resolvedOn(today).sortedWith(CHRONOLOGICAL)
    val (upcoming, past) = sorted.partition { !it.date.isBefore(today) }
    return upcoming + past.asReversed()
}

/**
 * The countdown an automatic widget shows: the next one, or the last one to have passed.
 *
 * Falling back to the most recent past countdown rather than to nothing keeps the widget
 * saying something once every countdown on the list has gone by — "4 days ago" is still the
 * answer to the question the widget was asked.
 */
fun automaticWidgetEvent(events: List<CountdownEvent>, today: LocalDate): CountdownEvent? =
    widgetSwitchOrder(events, today).firstOrNull()

/**
 * The countdown one widget instance should draw, given what it is bound to.
 *
 * An explicit id wins while the countdown it names still exists. A deleted countdown, an
 * old preference value, or [AUTO_WIDGET_BINDING] itself all fall through to the automatic
 * choice, which is also what a widget placed before this release already did by accident.
 */
fun widgetDisplayEvent(
    events: List<CountdownEvent>,
    binding: String?,
    today: LocalDate,
): CountdownEvent? {
    if (binding != null && binding != AUTO_WIDGET_BINDING) {
        events.resolvedOn(today).firstOrNull { it.id == binding }?.let { return it }
    }
    return automaticWidgetEvent(events, today)
}

/**
 * The countdown after [currentId] in [order], wrapping round at the end.
 *
 * An empty order has nothing to offer; an id that is not in the order — a countdown deleted
 * since the widget last drew — starts the walk from the top rather than going nowhere.
 */
fun nextWidgetEvent(order: List<CountdownEvent>, currentId: String?): CountdownEvent? {
    if (order.isEmpty()) return null
    val index = order.indexOfFirst { it.id == currentId }
    return order[(index + 1) % order.size]
}
