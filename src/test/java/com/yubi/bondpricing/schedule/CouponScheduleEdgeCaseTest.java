package com.yubi.bondpricing.schedule;

import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponConvention;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CouponScheduleEdgeCaseTest {

    private final CouponScheduleGenerator generator =
            new CouponScheduleGenerator();

    @Test
    void preservesEndOfMonthAcrossLeapYear() {
        Bond bond = createBond(
                LocalDate.of(2023, 8, 31),
                LocalDate.of(2025, 8, 31),
                CouponFrequency.SEMIANNUAL
        );

        List<LocalDate> dates = generator.generate(bond);

        assertEquals(
                List.of(
                        LocalDate.of(2024, 2, 29),
                        LocalDate.of(2024, 8, 31),
                        LocalDate.of(2025, 2, 28),
                        LocalDate.of(2025, 8, 31)
                ),
                dates
        );
    }

    @Test
    void preservesOriginalDayWhenPossible() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 30),
                LocalDate.of(2027, 1, 30),
                CouponFrequency.SEMIANNUAL
        );

        List<LocalDate> dates = generator.generate(bond);

        assertEquals(
                List.of(
                        LocalDate.of(2026, 7, 30),
                        LocalDate.of(2027, 1, 30)
                ),
                dates
        );
    }

    @Test
    void generatesShortFinalCouponPeriod() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 3, 15),
                CouponFrequency.SEMIANNUAL
        );

        List<LocalDate> dates = generator.generate(bond);

        assertEquals(
                List.of(
                        LocalDate.of(2026, 7, 15),
                        LocalDate.of(2027, 1, 15),
                        LocalDate.of(2027, 3, 15)
                ),
                dates
        );
    }

    @Test
    void doesNotDuplicateRegularMaturityDate() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2027, 1, 31),
                CouponFrequency.SEMIANNUAL
        );

        List<LocalDate> dates = generator.generate(bond);

        assertEquals(
                List.of(
                        LocalDate.of(2026, 7, 31),
                        LocalDate.of(2027, 1, 31)
                ),
                dates
        );

        assertEquals(
                dates.size(),
                dates.stream().distinct().count()
        );
    }

    @Test
    void generatedDatesAreStrictlyIncreasing() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2031, 1, 31),
                CouponFrequency.QUARTERLY
        );

        List<LocalDate> dates = generator.generate(bond);

        for (int index = 1; index < dates.size(); index++) {
            assertTrue(
                    dates.get(index - 1).isBefore(dates.get(index))
            );
        }
    }

    @Test
    void couponPeriodsAreContinuousAndEndAtMaturity() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 3, 15),
                CouponFrequency.SEMIANNUAL
        );

        List<CouponPeriod> periods =
                generator.generatePeriods(bond);

        assertFalse(periods.isEmpty());

        assertEquals(
                bond.issueDate(),
                periods.getFirst().accrualStartDate()
        );

        for (int index = 1; index < periods.size(); index++) {
            assertEquals(
                    periods.get(index - 1).accrualEndDate(),
                    periods.get(index).accrualStartDate()
            );
        }

        assertEquals(
                bond.maturityDate(),
                periods.getLast().accrualEndDate()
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