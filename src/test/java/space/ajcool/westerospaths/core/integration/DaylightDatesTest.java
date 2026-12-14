package space.ajcool.westerospaths.core.integration;

import org.junit.jupiter.api.Test;
import space.ajcool.westerospaths.core.data.TimeOfDay;
import space.ajcool.westerospaths.screens.widgets.TextValidationError;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for DaylightChangerStruggle date-frame conversion.
 */
class DaylightDatesTest {

    /**
     * UTC timezone used by the test-local DaylightChangerStruggle mirror.
     */
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    /**
     * Verifies remapped provider ticks stay below the range that caused visible float quantization.
     *
     * @throws TextValidationError when the fixture date is malformed
     */
    @Test
    void providerTicksStaySmall() throws TextValidationError {
        long ticks = DaylightDates.toProviderTicks(TimeOfDay.parse("24/09/310 08:29"));

        assertTrue(ticks > 0L);
        assertTrue(ticks < 100_000_000L);
    }

    /**
     * Verifies converted Westeros dates keep their provider day, month, and time of day.
     *
     * @throws TextValidationError when a fixture date is malformed
     */
    @Test
    void providerTicksPreserveDayMonthAndDayTime() throws TextValidationError {
        assertProviderDisplay("04/09/298 12:00");
        assertProviderDisplay("24/09/310 08:29");
        assertProviderDisplay("29/02/312 06:00");
        assertProviderDisplay("31/12/312 23:45");
        assertProviderDisplay("28/02/300 12:00");
        assertProviderDisplay("01/03/300 12:00");
        assertProviderDisplay("31/12/300 23:45");
    }

    /**
     * Verifies converted ticks are continuous while provider years do not wrap.
     *
     * @throws TextValidationError when a fixture date is malformed
     */
    @Test
    void providerTicksAreContinuousWithoutYearWrap() throws TextValidationError {
        assertProviderDeltaMatchesWesterosDelta("24/09/310 08:29", "24/09/310 08:44");
        assertProviderDeltaMatchesWesterosDelta("31/12/310 23:00", "01/01/311 01:00");
    }

    /**
     * Verifies provider years can be mapped back to the corresponding Westeros years.
     */
    @Test
    void westerosYearForMapsProviderYearsAroundLastWesterosYear() {
        assertEquals(310, DaylightDates.westerosYearFor(6, 310));
        assertEquals(311, DaylightDates.westerosYearFor(7, 311));
        assertEquals(312, DaylightDates.westerosYearFor(4, 312));
        assertEquals(300, DaylightDates.westerosYearFor(5, 300));
    }

    /**
     * Asserts that a provider tick value displays with the requested day, month, and time.
     *
     * @param text expected Westeros date-time
     * @throws TextValidationError when the fixture date is malformed
     */
    private static void assertProviderDisplay(String text) throws TextValidationError {
        long westerosTicks = TimeOfDay.parse(text);
        ProviderDateTime display = mirroredMinecraftTicksToDate(DaylightDates.toProviderTicks(westerosTicks));
        LocalDate date = TimeOfDay.date(westerosTicks);

        assertEquals(date.getDayOfMonth(), display.date().getDayOfMonth());
        assertEquals(date.getMonthValue(), display.date().getMonthValue());
        assertEquals(Math.floorMod(westerosTicks, TimeOfDay.DAY_TICKS), Math.floorMod(display.ticks(), TimeOfDay.DAY_TICKS));
    }

    /**
     * Asserts that provider and Westeros deltas match for two fixture times.
     *
     * @param startText start fixture date-time
     * @param endText   end fixture date-time
     * @throws TextValidationError when a fixture date is malformed
     */
    private static void assertProviderDeltaMatchesWesterosDelta(String startText, String endText) throws TextValidationError {
        long start = TimeOfDay.parse(startText);
        long end = TimeOfDay.parse(endText);

        assertEquals(end - start, DaylightDates.toProviderTicks(end) - DaylightDates.toProviderTicks(start));
    }

    /**
     * Mirrors DaylightChangerStruggle's Minecraft tick to date display conversion.
     *
     * @param ticks provider ticks to display
     * @return displayed provider date-time
     */
    private static ProviderDateTime mirroredMinecraftTicksToDate(long ticks) {
        long shiftedTicks = ticks + 6000L;
        long day = shiftedTicks / TimeOfDay.DAY_TICKS;
        long remainder = shiftedTicks % TimeOfDay.DAY_TICKS;
        int hour = (int) (remainder / 1000L);
        int minute = (int) ((remainder % 1000L) / 16L);
        int second = (int) ((((remainder % 1000L) % 16L) / 16.0D) * 60.0D);

        Calendar calendar = Calendar.getInstance(UTC, Locale.ENGLISH);
        calendar.clear();
        calendar.setLenient(true);
        calendar.set(0, Calendar.JANUARY, Math.toIntExact(day + 1L), hour, minute, second);

        LocalDate date = LocalDate.of(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        long displayTicks = (day * TimeOfDay.DAY_TICKS) + Math.floorMod(ticks, TimeOfDay.DAY_TICKS);
        return new ProviderDateTime(date, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), displayTicks);
    }

    /**
     * Displayed date-time returned by the mirrored provider conversion.
     *
     * @param date   displayed date
     * @param hour   displayed hour
     * @param minute displayed minute
     * @param ticks  displayed provider ticks
     */
    private record ProviderDateTime(LocalDate date, int hour, int minute, long ticks) {

    }
}
