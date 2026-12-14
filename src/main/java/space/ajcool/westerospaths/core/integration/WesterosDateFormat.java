package space.ajcool.westerospaths.core.integration;

import org.jetbrains.annotations.NotNull;

import java.io.Serial;
import java.text.FieldPosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.function.IntSupplier;

/**
 * Date formatter that keeps DaylightChangerStruggle's provider date but prints WesterosPaths' authored year.
 */
class WesterosDateFormat extends SimpleDateFormat {

    /**
     * Serialization identifier for the formatter subclass.
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Formatter that was installed by DaylightChangerStruggle before WesterosPaths wrapped it.
     */
    private final SimpleDateFormat original;

    /**
     * Supplies the last Westeros year sent to DaylightChangerStruggle.
     */
    private final IntSupplier lastWesterosYearSupplier;

    /**
     * Pattern copied from the wrapped formatter.
     */
    private final String originalPattern;

    /**
     * Calendar used to read the provider year from formatted dates.
     */
    private final Calendar providerCalendar;

    /**
     * Last Westeros year used to build {@link #delegate}.
     */
    private transient int delegateWesterosYear = Integer.MIN_VALUE;

    /**
     * Formatter with the year field replaced by a quoted Westeros year literal.
     */
    private transient SimpleDateFormat delegate;

    /**
     * Creates a formatter that maps provider years through {@link DaylightDates#lastWesterosYear()}.
     *
     * @param original formatter currently installed by DaylightChangerStruggle
     */
    WesterosDateFormat(SimpleDateFormat original) {
        this(original, DaylightDates::lastWesterosYear);
    }

    /**
     * Creates a formatter with an explicit last-year supplier for tests.
     *
     * @param original             formatter currently installed by DaylightChangerStruggle
     * @param lastWesterosYearSupplier source for the most recent Westeros year
     */
    WesterosDateFormat(SimpleDateFormat original, IntSupplier lastWesterosYearSupplier) {
        super(original.toPattern(), original.getDateFormatSymbols());
        this.original = (SimpleDateFormat) original.clone();
        this.lastWesterosYearSupplier = Objects.requireNonNull(lastWesterosYearSupplier, "lastWesterosYearSupplier");
        this.originalPattern = original.toPattern();
        setTimeZone(original.getTimeZone());
        setLenient(original.isLenient());
        providerCalendar = (Calendar) original.getCalendar().clone();
    }

    @Override
    public StringBuffer format(@NotNull Date date, @NotNull StringBuffer toAppendTo, @NotNull FieldPosition pos) {
        providerCalendar.setTime(date);
        int providerYear = providerCalendar.get(Calendar.YEAR);
        int westerosYear = DaylightDates.westerosYearFor(providerYear, lastWesterosYearSupplier.getAsInt());
        return delegate(westerosYear).format(date, toAppendTo, pos);
    }

    /**
     * Returns a formatter whose year field is pinned to a literal Westeros year.
     *
     * @param westerosYear Westeros year to print
     * @return cached delegate formatter
     */
    private SimpleDateFormat delegate(int westerosYear) {
        if (delegate != null && delegateWesterosYear == westerosYear) {
            return delegate;
        }

        SimpleDateFormat formatter = new SimpleDateFormat(westerosYearPattern(westerosYear), original.getDateFormatSymbols());
        formatter.setCalendar((Calendar) original.getCalendar().clone());
        formatter.setTimeZone(original.getTimeZone());
        formatter.setLenient(original.isLenient());
        delegate = formatter;
        delegateWesterosYear = westerosYear;
        return formatter;
    }

    /**
     * Builds the copied pattern with its calendar-year token replaced by a quoted literal.
     *
     * @param westerosYear Westeros year to inject
     * @return pattern that prints the supplied year literally
     */
    private String westerosYearPattern(int westerosYear) {
        return originalPattern.replace("yyyy", "'" + westerosYear + "'");
    }
}
