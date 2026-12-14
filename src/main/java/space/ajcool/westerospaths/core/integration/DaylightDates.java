package space.ajcool.westerospaths.core.integration;

import space.ajcool.westerospaths.core.data.TimeOfDay;

import java.time.LocalDate;
import java.time.Year;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Converts WesterosPaths marker times into DaylightChangerStruggle's static-time date frame.
 *
 * <p>DaylightChangerStruggle and parts of Minecraft's sky rendering path handle time through 32-bit floats. Passing
 * WesterosPaths' full 298-based timeline into that path produces visible sun jumps because float precision is coarse at
 * tens of billions of ticks. This class remaps only the provider-facing value into years 4-7 AD, preserving day,
 * month, leap-year status, and time of day while keeping the tick magnitude small.</p>
 *
 * <p>When a Westeros year congruent to 0 modulo 4 rolls over, the provider year wraps from 7 AD to 4 AD. The time of day
 * stays continuous, but DaylightChangerStruggle's displayed provider year and moon phase can jump. Gregorian century
 * years that are not leap years also map to Julian leap years; the authored timeline is not currently near those
 * dates.</p>
 */
public final class DaylightDates {

    /**
     * UTC timezone used to reproduce DaylightChangerStruggle's date math without daylight-saving offsets.
     */
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    /**
     * Number of milliseconds in one civil day.
     */
    private static final long DAY_MILLIS = 86_400_000L;

    /**
     * Last Westeros year whose provider offset was cached.
     */
    private static volatile int cachedYear = Integer.MIN_VALUE;

    /**
     * Cached provider tick offset for {@link #cachedYear}.
     */
    private static volatile long cachedOffsetTicks;

    /**
     * Prevents construction of this utility class.
     */
    private DaylightDates() {
    }

    /**
     * Calculates the DaylightChangerStruggle day index for a calendar date.
     *
     * @param date target calendar date
     * @return provider day index for the date
     */
    @SuppressWarnings("MagicConstant")
    static long providerDayIndex(LocalDate date) {
        Calendar base = calendar();
        base.set(0, Calendar.JANUARY, 1, 0, 0, 0);

        Calendar target = calendar();
        target.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth(), 0, 0, 0);

        long day = (target.getTimeInMillis() - base.getTimeInMillis()) / DAY_MILLIS;
        for (long candidate = day - 2L; candidate <= day + 2L; candidate++) {
            if (providerDate(candidate).equals(date)) {
                return candidate;
            }
        }

        return day;
    }

    /**
     * Converts WesterosPaths absolute ticks into DaylightChangerStruggle provider ticks.
     *
     * @param westerosTicks absolute ticks in WesterosPaths' storage timeline
     * @return ticks in DaylightChangerStruggle's date frame
     */
    public static long toProviderTicks(long westerosTicks) {
        return westerosTicks + yearOffsetTicks(TimeOfDay.date(westerosTicks).getYear());
    }

    /**
     * Maps a provider display year back to the nearest Westeros year around the last controlled Westeros year.
     *
     * @param providerYear provider year currently displayed by DaylightChangerStruggle
     * @param lastWesterosYear most recent Westeros year sent to DaylightChangerStruggle
     * @return Westeros year corresponding to the provider year
     */
    static int westerosYearFor(int providerYear, int lastWesterosYear) {
        return lastWesterosYear + (providerYear - providerYear(lastWesterosYear));
    }

    /**
     * Returns the most recent Westeros year used for a provider tick conversion.
     *
     * @return cached Westeros year, or the storage epoch year before any conversion has run
     */
    static int lastWesterosYear() {
        int year = cachedYear;
        if (year == Integer.MIN_VALUE) {
            return TimeOfDay.EPOCH.getYear();
        }

        return year;
    }

    /**
     * Returns the provider tick offset for a whole Westeros year.
     *
     * @param year Westeros calendar year
     * @return tick offset that maps the year's day-of-year values into the provider's low-magnitude frame
     */
    private static long yearOffsetTicks(int year) {
        if (cachedYear == year) {
            return cachedOffsetTicks;
        }

        synchronized (DaylightDates.class) {
            if (cachedYear == year) {
                return cachedOffsetTicks;
            }

            long offsetTicks = calculateYearOffsetTicks(year);
            cachedOffsetTicks = offsetTicks;
            cachedYear = year;
            return offsetTicks;
        }
    }

    /**
     * Calculates the provider tick offset for a whole Westeros year.
     *
     * @param year Westeros calendar year
     * @return provider tick offset for the year
     */
    private static long calculateYearOffsetTicks(int year) {
        LocalDate westerosYearStart = LocalDate.of(year, 1, 1);
        LocalDate providerYearStart = LocalDate.of(providerYear(year), 1, 1);
        long westerosStartDays = westerosYearStart.toEpochDay() - TimeOfDay.EPOCH.toEpochDay();
        long offsetDays = providerDayIndex(providerYearStart) - westerosStartDays;
        return offsetDays * TimeOfDay.DAY_TICKS;
    }

    /**
     * Maps a Westeros year to a nearby AD provider year with the same leap-year status.
     * Years such as 300 divide by four but are not leap years, so they use 5 AD, which is not one either.
     *
     * @param westerosYear Westeros calendar year
     * @return provider year in the range 4-7 AD
     */
    private static int providerYear(int westerosYear) {
        if (Math.floorMod(westerosYear, 4) == 0 && !Year.isLeap(westerosYear)) {
            return 5;
        }

        return 4 + Math.floorMod(westerosYear, 4);
    }

    /**
     * Creates the lenient hybrid calendar used by DaylightChangerStruggle date display code.
     *
     * @return calendar instance in UTC
     */
    private static Calendar calendar() {
        Calendar calendar = Calendar.getInstance(UTC, Locale.ENGLISH);
        calendar.clear();
        calendar.setLenient(true);
        return calendar;
    }

    /**
     * Resolves the calendar date displayed for a provider day index.
     *
     * @param day provider day index
     * @return displayed calendar date
     */
    private static LocalDate providerDate(long day) {
        Calendar calendar = calendar();
        calendar.set(0, Calendar.JANUARY, Math.toIntExact(day + 1L), 0, 0, 0);
        return LocalDate.of(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
    }
}
