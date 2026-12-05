
package com.yubi.bondpricing.calculator;

import com.yubi.bondpricing.domain.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DayCountCalculatorTest {

    private final DayCountCalculator calculator = new DayCountCalculator();

    private static final MathContext MC = MathContext.DECIMAL128;

    @Test
    void calculatesActual360() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 7, 1),
                DayCountConvention.ACT_360
        );

        BigDecimal expected = BigDecimal.valueOf(181)
                .divide(BigDecimal.valueOf(360), 20,
                        java.math.RoundingMode.HALF_UP);

        assertEquals(0, expected.compareTo(result.setScale(
                20, java.math.RoundingMode.HALF_UP
        )));
    }

    @Test
    void calculatesActual360AcrossLeapDay() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2024, 2, 28),
                LocalDate.of(2024, 3, 1),
                DayCountConvention.ACT_360
        );

        BigDecimal expected = BigDecimal.valueOf(2)
                .divide(BigDecimal.valueOf(360), MC);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void calculatesActual365Fixed() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                BigDecimal.ONE,
                result
        );
    }

    @Test
    void calculatesActual365FixedAcrossLeapYear() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal expected = BigDecimal.valueOf(366)
                .divide(BigDecimal.valueOf(365), MC);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void handlesLeapYearInActualActualIsda() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                DayCountConvention.ACT_ACT_ISDA
        );

        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    void calculatesPartialPeriodWithinLeapYear() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 7, 1),
                DayCountConvention.ACT_ACT_ISDA
        );

        BigDecimal expected = BigDecimal.valueOf(182)
                .divide(BigDecimal.valueOf(366), MC);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void splitsActualActualIsdaAcrossCalendarYears() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2023, 12, 31),
                LocalDate.of(2024, 1, 2),
                DayCountConvention.ACT_ACT_ISDA
        );

        BigDecimal expected = BigDecimal.ONE
                .divide(BigDecimal.valueOf(365), MC)
                .add(
                        BigDecimal.ONE.divide(
                                BigDecimal.valueOf(366), MC
                        )
                );

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void calculatesActualActualIsdaAcrossLeapYearBoundary() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2023, 12, 31),
                LocalDate.of(2024, 3, 1),
                DayCountConvention.ACT_ACT_ISDA
        );

        BigDecimal expected = BigDecimal.ONE
                .divide(BigDecimal.valueOf(365), MC)
                .add(
                        BigDecimal.valueOf(60)
                                .divide(BigDecimal.valueOf(366), MC)
                );

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void calculatesThirty360ForRegularPeriod() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2026, 7, 15),
                DayCountConvention.THIRTY_360_US
        );

        assertEquals(
                0,
                BigDecimal.valueOf(0.5).compareTo(result)
        );
    }

    @Test
    void adjustsThirtyFirstDayInThirty360() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 2, 28),
                DayCountConvention.THIRTY_360_US
        );

        BigDecimal expected = BigDecimal.valueOf(28)
                .divide(BigDecimal.valueOf(360), MC);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void adjustsFebruaryEndOfMonthAsStartDateInThirty360() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2026, 2, 28),
                LocalDate.of(2026, 3, 31),
                DayCountConvention.THIRTY_360_US
        );

        BigDecimal expected = BigDecimal.valueOf(30)
                .divide(BigDecimal.valueOf(360), MC);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void adjustsFebruaryEndOfMonthAtBothEndsInThirty360() {
        BigDecimal result = calculator.yearFraction(
                LocalDate.of(2024, 2, 29),
                LocalDate.of(2025, 2, 28),
                DayCountConvention.THIRTY_360_US
        );

        BigDecimal expected = BigDecimal.ONE;

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void returnsZeroForIdenticalDatesAcrossAllConventions() {
        LocalDate date = LocalDate.of(2026, 6, 15);

        for (DayCountConvention convention : DayCountConvention.values()) {
            BigDecimal result = calculator.yearFraction(
                    date,
                    date,
                    convention
            );

            assertEquals(
                    0,
                    BigDecimal.ZERO.compareTo(result),
                    "Expected zero for convention: " + convention
            );
        }
    }

    @Test
    void rejectsEndDateBeforeStartDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.yearFraction(
                        LocalDate.of(2026, 7, 1),
                        LocalDate.of(2026, 1, 1),
                        DayCountConvention.ACT_360
                )
        );
    }

    @Test
    void rejectsNullStartDate() {
        assertThrows(
                NullPointerException.class,
                () -> calculator.yearFraction(
                        null,
                        LocalDate.of(2026, 1, 1),
                        DayCountConvention.ACT_360
                )
        );
    }

    @Test
    void rejectsNullEndDate() {
        assertThrows(
                NullPointerException.class,
                () -> calculator.yearFraction(
                        LocalDate.of(2026, 1, 1),
                        null,
                        DayCountConvention.ACT_360
                )
        );
    }

    @Test
    void rejectsNullConvention() {
        assertThrows(
                NullPointerException.class,
                () -> calculator.yearFraction(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 2, 1),
                        null
                )
        );
    }
}
