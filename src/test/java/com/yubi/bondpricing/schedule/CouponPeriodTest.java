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
import static org.junit.jupiter.api.Assertions.assertThrows;

class CouponPeriodTest {

    @Test
    void shouldRejectAccrualStartDateAfterEndDate() {
        assertThrows(IllegalArgumentException.class, () ->
                new CouponPeriod(
                        LocalDate.of(2025, 7, 1),
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2025, 7, 1)
                )
        );
    }

    @Test
    void shouldRejectEqualAccrualStartAndEndDates() {
        LocalDate date = LocalDate.of(2025, 1, 1);

        assertThrows(IllegalArgumentException.class, () ->
                new CouponPeriod(date, date, date)
        );
    }

    @Test
    void shouldGenerateConnectedCouponPeriods() {
        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2025, 1, 31),
                LocalDate.of(2026, 1, 31),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_ACT_ISDA,
                CouponConvention.FIXED_PERIODIC
        );

        CouponScheduleGenerator generator = new CouponScheduleGenerator();

        List<CouponPeriod> periods = generator.generatePeriods(bond);

        assertEquals(2, periods.size());

        assertEquals(
                LocalDate.of(2025, 1, 31),
                periods.get(0).accrualStartDate()
        );
        assertEquals(
                LocalDate.of(2025, 7, 31),
                periods.get(0).accrualEndDate()
        );
        assertEquals(
                LocalDate.of(2025, 7, 31),
                periods.get(0).paymentDate()
        );

        assertEquals(
                periods.get(0).accrualEndDate(),
                periods.get(1).accrualStartDate()
        );
        assertEquals(
                LocalDate.of(2026, 1, 31),
                periods.get(1).accrualEndDate()
        );
    }
}