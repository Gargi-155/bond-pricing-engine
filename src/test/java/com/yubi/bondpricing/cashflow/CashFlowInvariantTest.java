package com.yubi.bondpricing.cashflow;

import com.yubi.bondpricing.calculator.DayCountCalculator;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponConvention;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import com.yubi.bondpricing.schedule.CouponScheduleGenerator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CashFlowInvariantTest {

    @Test
    void principalIsRepaidExactlyOnceAtMaturity() {
        CouponScheduleGenerator scheduleGenerator =
                new CouponScheduleGenerator();

        CashFlowGenerator cashFlowGenerator =
                new CashFlowGenerator(
                        scheduleGenerator,
                        new DayCountCalculator()
                );

        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2028, 1, 31),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_ACT_ISDA,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows =
                cashFlowGenerator.generate(bond);

        List<CashFlow> principalPayments = cashFlows.stream()
                .filter(cashFlow ->
                        cashFlow.principalAmount()
                                .compareTo(BigDecimal.ZERO) > 0
                )
                .toList();

        assertEquals(1, principalPayments.size());

        CashFlow finalCashFlow = principalPayments.getFirst();

        assertEquals(
                bond.maturityDate(),
                finalCashFlow.paymentDate()
        );

        assertEquals(
                0,
                finalCashFlow.principalAmount()
                        .compareTo(bond.faceValue())
        );

        BigDecimal totalPrincipal = cashFlows.stream()
                .map(CashFlow::principalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(
                0,
                totalPrincipal.compareTo(bond.faceValue())
        );
    }
}