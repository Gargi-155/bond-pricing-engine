
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.calculator.DayCountCalculator;
import com.yubi.bondpricing.calculator.DecimalMath;
import com.yubi.bondpricing.cashflow.CashFlow;
import com.yubi.bondpricing.cashflow.CashFlowGenerator;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.schedule.CouponPeriod;
import com.yubi.bondpricing.schedule.CouponScheduleGenerator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class BondPricingCalculator {

    private static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;

    private final CashFlowGenerator cashFlowGenerator;
    private final CouponScheduleGenerator scheduleGenerator;
    private final DayCountCalculator dayCountCalculator;

    public BondPricingCalculator(
            CashFlowGenerator cashFlowGenerator,
            CouponScheduleGenerator scheduleGenerator,
            DayCountCalculator dayCountCalculator
    ) {
        this.cashFlowGenerator = Objects.requireNonNull(
                cashFlowGenerator,
                "Cash-flow generator cannot be null"
        );
        this.scheduleGenerator = Objects.requireNonNull(
                scheduleGenerator,
                "Schedule generator cannot be null"
        );
        this.dayCountCalculator = Objects.requireNonNull(
                dayCountCalculator,
                "Day-count calculator cannot be null"
        );
    }

    public BondPrice price(Bond bond, BondPricingRequest request) {
        Objects.requireNonNull(bond, "Bond cannot be null");
        Objects.requireNonNull(request, "Pricing request cannot be null");

        LocalDate settlementDate = request.settlementDate();

        if (settlementDate.isBefore(bond.issueDate())) {
            throw new IllegalArgumentException(
                    "Settlement date cannot be before issue date"
            );
        }

        if (!settlementDate.isBefore(bond.maturityDate())) {
            throw new IllegalArgumentException(
                    "Settlement date must be before maturity date"
            );
        }

        List<CashFlow> cashFlows = cashFlowGenerator.generate(bond);

        BigDecimal dirtyPrice = calculateDirtyPrice(
                bond,
                request,
                cashFlows
        );

        BigDecimal accruedInterest = calculateAccruedInterest(
                bond,
                settlementDate,
                cashFlows
        );

        BigDecimal cleanPrice = dirtyPrice.subtract(accruedInterest);

        return new BondPrice(
                settlementDate,
                dirtyPrice,
                accruedInterest,
                cleanPrice
        );
    }

    private BigDecimal calculateDirtyPrice(
            Bond bond,
            BondPricingRequest request,
            List<CashFlow> cashFlows
    ) {
        BigDecimal dirtyPrice = BigDecimal.ZERO;

        BigDecimal compoundingFrequency = BigDecimal.valueOf(
                bond.couponFrequency().getPaymentsPerYear()
        );

        BigDecimal periodicYield = request.marketYield().divide(
                compoundingFrequency,
                MATH_CONTEXT
        );

        BigDecimal discountBase = BigDecimal.ONE.add(
                periodicYield,
                MATH_CONTEXT
        );

        for (CashFlow cashFlow : cashFlows) {
            if (!cashFlow.paymentDate().isAfter(request.settlementDate())) {
                continue;
            }

            BigDecimal timeToPayment = dayCountCalculator.yearFraction(
                    request.settlementDate(),
                    cashFlow.paymentDate(),
                    bond.dayCountConvention()
            );

            BigDecimal discountExponent = timeToPayment
                    .multiply(compoundingFrequency, MATH_CONTEXT)
                    .negate();

            BigDecimal discountFactor = DecimalMath.pow(
                    discountBase,
                    discountExponent,
                    MATH_CONTEXT
            );

            BigDecimal discountedCashFlow = cashFlow.totalAmount()
                    .multiply(discountFactor, MATH_CONTEXT);

            dirtyPrice = dirtyPrice.add(
                    discountedCashFlow,
                    MATH_CONTEXT
            );
        }

        return dirtyPrice;
    }

    private BigDecimal calculateAccruedInterest(
            Bond bond,
            LocalDate settlementDate,
            List<CashFlow> cashFlows
    ) {
        List<CouponPeriod> periods =
                scheduleGenerator.generatePeriods(bond);

        for (int index = 0; index < periods.size(); index++) {
            CouponPeriod period = periods.get(index);

            boolean settlementWithinPeriod =
                    !settlementDate.isBefore(period.accrualStartDate())
                            && settlementDate.isBefore(period.accrualEndDate());

            if (!settlementWithinPeriod) {
                continue;
            }

            BigDecimal accruedYearFraction =
                    dayCountCalculator.yearFraction(
                            period.accrualStartDate(),
                            settlementDate,
                            bond.dayCountConvention()
                    );

            BigDecimal fullPeriodYearFraction =
                    dayCountCalculator.yearFraction(
                            period.accrualStartDate(),
                            period.accrualEndDate(),
                            bond.dayCountConvention()
                    );

            BigDecimal couponAmount = cashFlows.get(index).couponAmount();

            return couponAmount.multiply(
                    accruedYearFraction.divide(
                            fullPeriodYearFraction,
                            MATH_CONTEXT
                    ),
                    MATH_CONTEXT
            );
        }

        throw new IllegalStateException(
                "No coupon period found for settlement date"
        );
    }
}
