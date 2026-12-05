package com.yubi.bondpricing.cashflow;

import com.yubi.bondpricing.calculator.DayCountCalculator;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponConvention;
import com.yubi.bondpricing.schedule.CouponPeriod;
import com.yubi.bondpricing.schedule.CouponScheduleGenerator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CashFlowGenerator {

    private static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;

    private final CouponScheduleGenerator scheduleGenerator;
    private final DayCountCalculator dayCountCalculator;

    public CashFlowGenerator(
            CouponScheduleGenerator scheduleGenerator,
            DayCountCalculator dayCountCalculator
    ) {
        this.scheduleGenerator = Objects.requireNonNull(
                scheduleGenerator,
                "Schedule generator cannot be null"
        );

        this.dayCountCalculator = Objects.requireNonNull(
                dayCountCalculator,
                "Day-count calculator cannot be null"
        );
    }

    public List<CashFlow> generate(Bond bond) {
        Objects.requireNonNull(bond, "Bond cannot be null");

        List<CouponPeriod> periods = scheduleGenerator.generatePeriods(bond);
        List<CashFlow> cashFlows = new ArrayList<>(periods.size());

        for (int index = 0; index < periods.size(); index++) {
            CouponPeriod period = periods.get(index);

            BigDecimal yearFraction = dayCountCalculator.yearFraction(
                    period.accrualStartDate(),
                    period.accrualEndDate(),
                    bond.dayCountConvention()
            );

            BigDecimal couponAmount = calculateCouponAmount(
                    bond,
                    period,
                    index,
                    yearFraction
            );

            BigDecimal principalAmount =
                    period.paymentDate().equals(bond.maturityDate())
                            ? bond.faceValue()
                            : BigDecimal.ZERO;

            cashFlows.add(new CashFlow(
                    period.paymentDate(),
                    couponAmount,
                    principalAmount
            ));
        }

        return List.copyOf(cashFlows);
    }

    private BigDecimal calculateCouponAmount(
            Bond bond,
            CouponPeriod period,
            int periodIndex,
            BigDecimal actualYearFraction
    ) {
        if (bond.couponConvention() == CouponConvention.DAY_COUNT_ACCRUAL) {
            return bond.faceValue()
                    .multiply(bond.couponRate(), MATH_CONTEXT)
                    .multiply(actualYearFraction, MATH_CONTEXT);
        }

        BigDecimal regularCoupon = bond.faceValue()
                .multiply(bond.couponRate(), MATH_CONTEXT)
                .divide(
                        BigDecimal.valueOf(
                                bond.couponFrequency().getPaymentsPerYear()
                        ),
                        MATH_CONTEXT
                );

        LocalDate referencePeriodEnd = getReferencePeriodEnd(
                bond,
                periodIndex
        );

        if (period.accrualEndDate().equals(referencePeriodEnd)) {
            return regularCoupon;
        }

        BigDecimal referenceYearFraction = dayCountCalculator.yearFraction(
                period.accrualStartDate(),
                referencePeriodEnd,
                bond.dayCountConvention()
        );

        if (referenceYearFraction.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Reference period must have a positive year fraction"
            );
        }

        return regularCoupon.multiply(
                actualYearFraction.divide(referenceYearFraction, MATH_CONTEXT),
                MATH_CONTEXT
        );
    }

    private LocalDate getReferencePeriodEnd(Bond bond, int periodIndex) {
        int monthsBetweenPayments =
                12 / bond.couponFrequency().getPaymentsPerYear();

        long monthsToAdd = Math.multiplyExact(
                (long) periodIndex + 1,
                monthsBetweenPayments
        );

        LocalDate issueDate = bond.issueDate();
        YearMonth targetMonth = YearMonth.from(issueDate).plusMonths(monthsToAdd);

        boolean preserveMonthEnd = issueDate.equals(
                issueDate.with(TemporalAdjusters.lastDayOfMonth())
        );

        int referenceDay = preserveMonthEnd
                ? targetMonth.lengthOfMonth()
                : Math.min(issueDate.getDayOfMonth(), targetMonth.lengthOfMonth());

        return targetMonth.atDay(referenceDay);
    }
}