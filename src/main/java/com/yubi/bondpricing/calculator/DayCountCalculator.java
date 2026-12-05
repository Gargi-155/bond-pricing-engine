
package com.yubi.bondpricing.calculator;

import com.yubi.bondpricing.domain.DayCountConvention;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;

public class DayCountCalculator {

    private static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;

    private static final BigDecimal DAYS_IN_COMMON_YEAR =
            BigDecimal.valueOf(365);

    private static final BigDecimal DAYS_IN_LEAP_YEAR =
            BigDecimal.valueOf(366);

    private static final BigDecimal DAYS_IN_360 =
            BigDecimal.valueOf(360);

    public BigDecimal yearFraction(
            LocalDate startDate,
            LocalDate endDate,
            DayCountConvention convention
    ) {
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(endDate, "End date cannot be null");
        Objects.requireNonNull(convention, "Convention cannot be null");

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        if (startDate.equals(endDate)) {
            return BigDecimal.ZERO;
        }

        return switch (convention) {
            case ACT_ACT_ISDA -> actualActualIsda(startDate, endDate);
            case ACT_360 -> actualDays(startDate, endDate)
                    .divide(DAYS_IN_360, MATH_CONTEXT);
            case ACT_365_FIXED -> actualDays(startDate, endDate)
                    .divide(DAYS_IN_COMMON_YEAR, MATH_CONTEXT);
            case THIRTY_360_US -> thirty360Us(startDate, endDate);
        };
    }

    private BigDecimal actualActualIsda(
            LocalDate startDate,
            LocalDate endDate
    ) {
        BigDecimal fraction = BigDecimal.ZERO;
        LocalDate currentDate = startDate;

        while (currentDate.isBefore(endDate)) {
            LocalDate yearEnd = currentDate
                    .with(TemporalAdjusters.lastDayOfYear())
                    .plusDays(1);

            LocalDate segmentEnd = endDate.isBefore(yearEnd)
                    ? endDate
                    : yearEnd;

            long days = ChronoUnit.DAYS.between(currentDate, segmentEnd);
            int daysInYear = currentDate.lengthOfYear();

            BigDecimal denominator = daysInYear == 366
                    ? DAYS_IN_LEAP_YEAR
                    : DAYS_IN_COMMON_YEAR;

            BigDecimal segmentFraction = BigDecimal.valueOf(days)
                    .divide(denominator, MATH_CONTEXT);

            fraction = fraction.add(segmentFraction);
            currentDate = segmentEnd;
        }

        return fraction;
    }

    private BigDecimal actualDays(
            LocalDate startDate,
            LocalDate endDate
    ) {
        return BigDecimal.valueOf(
                ChronoUnit.DAYS.between(startDate, endDate)
        );
    }

    private BigDecimal thirty360Us(
            LocalDate startDate,
            LocalDate endDate
    ) {
        int startDay = startDate.getDayOfMonth();
        int endDay = endDate.getDayOfMonth();

        boolean startIsLastDayOfFebruary =
                startDate.getMonthValue() == 2
                        && startDay == startDate.lengthOfMonth();

        boolean endIsLastDayOfFebruary =
                endDate.getMonthValue() == 2
                        && endDay == endDate.lengthOfMonth();

        if (startIsLastDayOfFebruary) {
            startDay = 30;
        }

        if (endIsLastDayOfFebruary && startIsLastDayOfFebruary) {
            endDay = 30;
        }

        if (startDay == 31) {
            startDay = 30;
        }

        if (endDay == 31 && startDay >= 30) {
            endDay = 30;
        }

        long days = 360L * (endDate.getYear() - startDate.getYear())
                + 30L * (endDate.getMonthValue() - startDate.getMonthValue())
                + endDay - startDay;

        return BigDecimal.valueOf(days)
                .divide(DAYS_IN_360, MATH_CONTEXT);
    }
}
