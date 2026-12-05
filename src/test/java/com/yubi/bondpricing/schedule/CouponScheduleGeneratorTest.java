
package com.yubi.bondpricing.schedule;

import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponConvention;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CouponScheduleGeneratorTest {

    private final CouponScheduleGenerator generator =
            new CouponScheduleGenerator();

    @Test
    void shouldGenerateRegularSemiannualSchedule() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 31),
                LocalDate.of(2027, 1, 31),
                CouponFrequency.SEMIANNUAL
        );

        assertEquals(List.of(
                LocalDate.of(2025, 7, 31),
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 7, 31),
                LocalDate.of(2027, 1, 31)
        ), generator.generate(bond));
    }

    @Test
    void shouldPreserveMonthEndForQuarterlySchedule() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 31),
                LocalDate.of(2026, 1, 31),
                CouponFrequency.QUARTERLY
        );

        assertEquals(List.of(
                LocalDate.of(2025, 4, 30),
                LocalDate.of(2025, 7, 31),
                LocalDate.of(2025, 10, 31),
                LocalDate.of(2026, 1, 31)
        ), generator.generate(bond));
    }

    @Test
    void shouldPreserveOriginalDayWhenPossible() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 15),
                LocalDate.of(2026, 1, 15),
                CouponFrequency.QUARTERLY
        );

        assertEquals(List.of(
                LocalDate.of(2025, 4, 15),
                LocalDate.of(2025, 7, 15),
                LocalDate.of(2025, 10, 15),
                LocalDate.of(2026, 1, 15)
        ), generator.generate(bond));
    }

    @Test
    void shouldIncludeShortFinalCouponPeriod() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 15),
                LocalDate.of(2026, 11, 15),
                CouponFrequency.SEMIANNUAL
        );

        assertEquals(List.of(
                LocalDate.of(2025, 7, 15),
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2026, 7, 15),
                LocalDate.of(2026, 11, 15)
        ), generator.generate(bond));
    }

    @Test
    void shouldHandleLeapDayIssueDate() {
        Bond bond = createBond(
                LocalDate.of(2024, 2, 29),
                LocalDate.of(2028, 2, 29),
                CouponFrequency.ANNUAL
        );

        assertEquals(List.of(
                LocalDate.of(2025, 2, 28),
                LocalDate.of(2026, 2, 28),
                LocalDate.of(2027, 2, 28),
                LocalDate.of(2028, 2, 29)
        ), generator.generate(bond));
    }

    @Test
    void shouldPreserveDayThirtyWhenMonthHasFewerDays() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 30),
                LocalDate.of(2026, 1, 30),
                CouponFrequency.QUARTERLY
        );

        assertEquals(List.of(
                LocalDate.of(2025, 4, 30),
                LocalDate.of(2025, 7, 30),
                LocalDate.of(2025, 10, 30),
                LocalDate.of(2026, 1, 30)
        ), generator.generate(bond));
    }

    @Test
    void shouldIncludeMaturityBeforeFirstRegularCoupon() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 15),
                LocalDate.of(2025, 3, 1),
                CouponFrequency.SEMIANNUAL
        );

        assertEquals(
                List.of(LocalDate.of(2025, 3, 1)),
                generator.generate(bond)
        );
    }

    @Test
    void shouldIncludeMaturityDateExactlyOnce() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 7, 1),
                CouponFrequency.SEMIANNUAL
        );

        List<LocalDate> dates = generator.generate(bond);

        assertEquals(1, dates.stream()
                .filter(bond.maturityDate()::equals)
                .count());
    }

    @Test
    void shouldNotIncludeIssueDate() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                CouponFrequency.ANNUAL
        );

        assertFalse(generator.generate(bond).contains(bond.issueDate()));
    }

    @Test
    void shouldGenerateStrictlyIncreasingDates() {
        Bond bond = createBond(
                LocalDate.of(2025, 1, 31),
                LocalDate.of(2028, 1, 31),
                CouponFrequency.QUARTERLY
        );

        List<LocalDate> dates = generator.generate(bond);

        for (int i = 1; i < dates.size(); i++) {
            assertTrue(dates.get(i).isAfter(dates.get(i - 1)));
        }
    }

    @Test
    void shouldRejectNullBond() {
        assertThrows(
                NullPointerException.class,
                () -> generator.generate(null)
        );
    }

    private Bond createBond(
            LocalDate issueDate,
            LocalDate maturityDate,
            CouponFrequency frequency
    ) {
        return new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                issueDate,
                maturityDate,
                frequency,
                DayCountConvention.ACT_ACT_ISDA,
                CouponConvention.FIXED_PERIODIC
        );
    }
}
