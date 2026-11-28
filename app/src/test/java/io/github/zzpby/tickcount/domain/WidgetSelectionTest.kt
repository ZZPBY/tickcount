package io.github.zzpby.tickcount.domain

import io.github.zzpby.tickcount.data.CountdownEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/**
 * Which countdown a single widget draws, and the order its switch button walks.
 *
 * The two questions are the same list in the same order: an automatic widget draws the
 * first entry, and pressing the switch hands out the next one. Pinning both here keeps
 * them from drifting apart.
 */
class WidgetSelectionTest {

    private val today = LocalDate.of(2026, 11, 28)

    private fun event(
        date: LocalDate,
        title: String,
        time: LocalTime? = null,
        repeatsYearly: Boolean = false,
    ) = CountdownEvent(
        id = "$date-$title-${time ?: "all"}",
        date = date,
        title = title,
        time = time,
        repeatsYearly = repeatsYearly,
    )

    // ---------------------------------------------------------------- automatic

    @Test
    fun `automatic shows the nearest day still ahead`() {
        val events = listOf(
            event(LocalDate.of(2026, 12, 24), "far"),
            event(LocalDate.of(2026, 11, 30), "near"),
            event(LocalDate.of(2026, 11, 20), "past"),
        )

        assertEquals("near", automaticWidgetEvent(events, today)?.title)
    }

    @Test
    fun `automatic ignores what has gone by while something is ahead`() {
        val events = listOf(
            event(today.minusDays(1), "yesterday"),
            event(today, "today"),
            event(today.plusDays(2), "later"),
        )

        assertEquals("today", automaticWidgetEvent(events, today)?.title)
    }

    @Test
    fun `automatic falls back to the most recent day behind`() {
        val events = listOf(
            event(LocalDate.of(2020, 1, 1), "old"),
            event(today.minusDays(3), "recent"),
            event(today.minusDays(30), "older"),
        )

        assertEquals("recent", automaticWidgetEvent(events, today)?.title)
    }

    @Test
    fun `a yearly countdown is resolved before it is chosen`() {
        // Stored years ago; the next time it comes round is what belongs on the widget.
        val birthday = event(
            LocalDate.of(2000, 3, 4),
            "birthday",
            repeatsYearly = true,
        )

        val chosen = automaticWidgetEvent(listOf(birthday), today)

        assertEquals(LocalDate.of(2027, 3, 4), chosen?.date)
        assertEquals("birthday", chosen?.title)
    }

    @Test
    fun `an explicit binding wins over the automatic choice`() {
        val bound = event(LocalDate.of(2027, 1, 1), "bound")
        val near = event(today.plusDays(1), "near")

        val chosen = widgetDisplayEvent(
            events = listOf(near, bound),
            binding = bound.id,
            today = today,
        )

        assertEquals("bound", chosen?.title)
    }

    @Test
    fun `the automatic marker is not looked up as an id`() {
        val near = event(today.plusDays(1), "near")

        val chosen = widgetDisplayEvent(
            events = listOf(near),
            binding = AUTO_WIDGET_BINDING,
            today = today,
        )

        assertEquals("near", chosen?.title)
    }

    @Test
    fun `a deleted countdown falls back instead of going blank`() {
        val near = event(today.plusDays(1), "near")

        val chosen = widgetDisplayEvent(
            events = listOf(near),
            binding = "a-countdown-that-is-gone",
            today = today,
        )

        assertEquals("near", chosen?.title)
    }

    @Test
    fun `a widget with nothing saved still has something to draw`() {
        val near = event(today.plusDays(1), "near")

        assertEquals("near", widgetDisplayEvent(listOf(near), null, today)?.title)
        assertNull(widgetDisplayEvent(emptyList(), null, today))
    }

    // ------------------------------------------------------------------- switch

    @Test
    fun `the switch walks future countdowns before past ones`() {
        val events = listOf(
            event(LocalDate.of(2026, 12, 5), "later"),
            event(LocalDate.of(2026, 11, 30), "sooner"),
            event(LocalDate.of(2026, 11, 1), "recent past"),
            event(LocalDate.of(2020, 1, 1), "old past"),
            event(today, "today"),
        )

        assertEquals(
            listOf("today", "sooner", "later", "recent past", "old past"),
            widgetSwitchOrder(events, today).map { it.title },
        )
    }

    @Test
    fun `same-day countdowns switch in time order`() {
        val events = listOf(
            event(today, "afternoon", time = LocalTime.of(14, 0)),
            event(today, "morning", time = LocalTime.of(9, 0)),
            event(today, "all day"),
        )

        assertEquals(
            listOf("all day", "morning", "afternoon"),
            widgetSwitchOrder(events, today).map { it.title },
        )
    }

    @Test
    fun `the switch wraps from the last back to the first`() {
        val order = listOf(
            event(today.plusDays(1), "first"),
            event(today.plusDays(2), "second"),
            event(today.plusDays(3), "third"),
        )

        assertEquals("second", nextWidgetEvent(order, order[0].id)?.title)
        assertEquals("first", nextWidgetEvent(order, order[2].id)?.title)
    }

    @Test
    fun `an unknown current countdown starts the walk at the top`() {
        val order = listOf(
            event(today.plusDays(1), "first"),
            event(today.plusDays(2), "second"),
        )

        assertEquals("first", nextWidgetEvent(order, null)?.title)
        assertEquals("first", nextWidgetEvent(order, "gone")?.title)
    }

    @Test
    fun `there is nothing to switch through when nothing was saved`() {
        assertNull(nextWidgetEvent(emptyList(), null))
    }
}
