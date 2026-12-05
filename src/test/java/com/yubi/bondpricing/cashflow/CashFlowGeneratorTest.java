
package com.yubi.bondpricing.cashflow;

import com.yubi.bondpricing.calculator.DayCountCalculator;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponConvention;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import com.yubi.bondpricing.schedule.CouponScheduleGenerator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowGeneratorTest {

    private final CashFlowGenerator generator = new CashFlowGenerator(
            new CouponScheduleGenerator(),
            new DayCountCalculator()
    );

    @Test
    void generatesRegularFixedPeriodicSemiannualCoupons() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 1, 15),
                DayCountConvention.ACT_360,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertEquals(2, cashFlows.size());
        assertMoney("30", cashFlows.get(0).couponAmount());
        assertMoney("30", cashFlows.get(1).couponAmount());
    }

    @Test
    void generatesAnnualCoupon() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 1, 15),
                CouponFrequency.ANNUAL,
                new BigDecimal("0.06"),
                DayCountConvention.ACT_365_FIXED,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertEquals(1, cashFlows.size());
        assertMoney("60", cashFlows.get(0).couponAmount());
        assertMoney("1000", cashFlows.get(0).principalAmount());
    }

    @Test
    void generatesQuarterlyCoupons() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 1, 15),
                CouponFrequency.QUARTERLY,
                new BigDecimal("0.06"),
                DayCountConvention.ACT_365_FIXED,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertEquals(4, cashFlows.size());

        for (int index = 0; index < cashFlows.size(); index++) {
            assertMoney("15", cashFlows.get(index).couponAmount());
        }
    }

    @Test
    void generatesDayCountAccrualCouponUsingActualYearFraction() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2026, 7, 15),
                DayCountConvention.ACT_360,
                CouponConvention.DAY_COUNT_ACCRUAL
        );

        CashFlow cashFlow = generator.generate(bond).get(0);

        BigDecimal expected = new BigDecimal("1000")
                .multiply(new BigDecimal("0.06"))
                .multiply(new BigDecimal("181"))
                .divide(new BigDecimal("360"), java.math.MathContext.DECIMAL128);

        assertMoney(expected.toPlainString(), cashFlow.couponAmount());
    }

    @Test
    void calculatesDayCountAccrualAcrossLeapYear() {
        Bond bond = createBond(
                LocalDate.of(2028, 1, 15),
                LocalDate.of(2028, 7, 15),
                CouponFrequency.SEMIANNUAL,
                new BigDecimal("0.06"),
                DayCountConvention.ACT_ACT_ISDA,
                CouponConvention.DAY_COUNT_ACCRUAL
        );

        CashFlow cashFlow = generator.generate(bond).get(0);

        assertMoney(
                "29.83606557377049180327868852459016",
                cashFlow.couponAmount()
        );
    }

    @Test
    void generatesShortFinalCouponForFixedPeriodicConvention() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 10, 15),
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);
        CashFlow finalCashFlow = cashFlows.get(cashFlows.size() - 1);

        assertMoney("15", finalCashFlow.couponAmount());
        assertMoney("1000", finalCashFlow.principalAmount());
        assertMoney("1015", finalCashFlow.totalAmount());
    }

    @Test
    void generatesShortFinalCouponForDayCountAccrualConvention() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 10, 15),
                DayCountConvention.THIRTY_360_US,
                CouponConvention.DAY_COUNT_ACCRUAL
        );

        List<CashFlow> cashFlows = generator.generate(bond);
        CashFlow finalCashFlow = cashFlows.get(cashFlows.size() - 1);

        assertMoney("15", finalCashFlow.couponAmount());
    }

    @Test
    void generatesQuarterlyShortFinalCoupon() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 11, 15),
                CouponFrequency.QUARTERLY,
                new BigDecimal("0.06"),
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);
        CashFlow finalCashFlow = cashFlows.get(cashFlows.size() - 1);

        assertEquals(8, cashFlows.size());
        assertMoney("5", finalCashFlow.couponAmount());
        assertMoney("1000", finalCashFlow.principalAmount());
        assertEquals(
                LocalDate.of(2027, 11, 15),
                finalCashFlow.paymentDate()
        );
    }

    @Test
    void paysPrincipalOnlyAtMaturity() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 1, 15),
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertMoney("0", cashFlows.get(0).principalAmount());
        assertMoney("1000", cashFlows.get(1).principalAmount());

        long principalPayments = cashFlows.stream()
                .filter(flow -> flow.principalAmount()
                        .compareTo(BigDecimal.ZERO) > 0)
                .count();

        assertEquals(1, principalPayments);
    }

    @Test
    void totalPrincipalRepaymentEqualsFaceValue() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2028, 1, 15),
                CouponFrequency.QUARTERLY,
                new BigDecimal("0.06"),
                DayCountConvention.ACT_365_FIXED,
                CouponConvention.FIXED_PERIODIC
        );

        BigDecimal totalPrincipal = generator.generate(bond)
                .stream()
                .map(CashFlow::principalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertMoney("1000", totalPrincipal);
    }

    @Test
    void cashFlowsAreInStrictChronologicalOrder() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2028, 1, 15),
                CouponFrequency.QUARTERLY,
                new BigDecimal("0.06"),
                DayCountConvention.ACT_365_FIXED,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        for (int index = 1; index < cashFlows.size(); index++) {
            assertTrue(
                    cashFlows.get(index).paymentDate()
                            .isAfter(cashFlows.get(index - 1).paymentDate())
            );
        }
    }

    @Test
    void finalCashFlowOccursExactlyAtMaturity() {
        LocalDate maturityDate = LocalDate.of(2027, 11, 15);

        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                maturityDate,
                CouponFrequency.QUARTERLY,
                new BigDecimal("0.06"),
                DayCountConvention.ACT_365_FIXED,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertEquals(
                maturityDate,
                cashFlows.get(cashFlows.size() - 1).paymentDate()
        );

        assertTrue(
                cashFlows.stream()
                        .allMatch(flow ->
                                !flow.paymentDate().isAfter(maturityDate))
        );
    }

    @Test
    void generatesZeroCouponBondCashFlows() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 1, 15),
                CouponFrequency.SEMIANNUAL,
                BigDecimal.ZERO,
                DayCountConvention.ACT_365_FIXED,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertEquals(2, cashFlows.size());

        for (CashFlow cashFlow : cashFlows) {
            assertMoney("0", cashFlow.couponAmount());
        }

        assertMoney("0", cashFlows.get(0).principalAmount());
        assertMoney("1000", cashFlows.get(1).principalAmount());
    }

    @Test
    void returnsImmutableCashFlowList() {
        Bond bond = createBond(
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 1, 15),
                DayCountConvention.THIRTY_360_US,
                CouponConvention.FIXED_PERIODIC
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertThrows(
                UnsupportedOperationException.class,
                () -> cashFlows.add(cashFlows.get(0))
        );
    }

    @Test
    void rejectsNullBond() {
        assertThrows(
                NullPointerException.class,
                () -> generator.generate(null)
        );
    }

    private Bond createBond(
            LocalDate issueDate,
            LocalDate maturityDate,
            DayCountConvention dayCountConvention,
            CouponConvention couponConvention
    ) {
        return createBond(
                issueDate,
                maturityDate,
                CouponFrequency.SEMIANNUAL,
                new BigDecimal("0.06"),
                dayCountConvention,
                couponConvention
        );
    }

    private Bond createBond(
            LocalDate issueDate,
            LocalDate maturityDate,
            CouponFrequency frequency,
            BigDecimal couponRate,
            DayCountConvention dayCountConvention,
            CouponConvention couponConvention
    ) {
        return new Bond(
                new BigDecimal("1000"),
                couponRate,
                issueDate,
                maturityDate,
                frequency,
                dayCountConvention,
                couponConvention
        );
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                () -> "Expected " + expected + " but got " + actual
        );
    }
}
