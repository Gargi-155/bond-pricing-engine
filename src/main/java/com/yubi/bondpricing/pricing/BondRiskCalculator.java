
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.calculator.DayCountCalculator;
import com.yubi.bondpricing.calculator.DecimalMath;
import com.yubi.bondpricing.cashflow.CashFlow;
import com.yubi.bondpricing.cashflow.CashFlowGenerator;
import com.yubi.bondpricing.domain.Bond;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class BondRiskCalculator {

    private static final MathContext MATH_CONTEXT =
            MathContext.DECIMAL128;

    private static final BigDecimal TWO =
            BigDecimal.valueOf(2);

    private static final BigDecimal ONE_BASIS_POINT =
            new BigDecimal("0.0001");

    private final BondPricingCalculator pricingCalculator;
    private final CashFlowGenerator cashFlowGenerator;
    private final DayCountCalculator dayCountCalculator;

    public BondRiskCalculator(
            BondPricingCalculator pricingCalculator,
            CashFlowGenerator cashFlowGenerator,
            DayCountCalculator dayCountCalculator
    ) {
        this.pricingCalculator = Objects.requireNonNull(
                pricingCalculator,
                "Pricing calculator cannot be null"
        );

        this.cashFlowGenerator = Objects.requireNonNull(
                cashFlowGenerator,
                "Cash-flow generator cannot be null"
        );

        this.dayCountCalculator = Objects.requireNonNull(
                dayCountCalculator,
                "Day-count calculator cannot be null"
        );
    }

    public BondRiskMetrics calculate(
            Bond bond,
            BondPricingRequest request
    ) {
        Objects.requireNonNull(bond, "Bond cannot be null");
        Objects.requireNonNull(request, "Pricing request cannot be null");

        BigDecimal dirtyPrice = pricingCalculator
                .price(bond, request)
                .dirtyPrice();

        if (dirtyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Dirty price must be greater than zero"
            );
        }

        BigDecimal frequency = BigDecimal.valueOf(
                bond.couponFrequency().getPaymentsPerYear()
        );

        BigDecimal periodicYield = request.marketYield().divide(
                frequency,
                MATH_CONTEXT
        );

        BigDecimal discountBase = BigDecimal.ONE.add(
                periodicYield,
                MATH_CONTEXT
        );

        BigDecimal weightedTime = BigDecimal.ZERO;
        BigDecimal convexityNumerator = BigDecimal.ZERO;

        List<CashFlow> cashFlows = cashFlowGenerator.generate(bond);

        for (CashFlow cashFlow : cashFlows) {
            if (!cashFlow.paymentDate().isAfter(request.settlementDate())) {
                continue;
            }

            BigDecimal time = dayCountCalculator.yearFraction(
                    request.settlementDate(),
                    cashFlow.paymentDate(),
                    bond.dayCountConvention()
            );

            BigDecimal exponent = time.multiply(
                    frequency,
                    MATH_CONTEXT
            );

            BigDecimal discountFactor = DecimalMath.pow(
                    discountBase,
                    exponent.negate(),
                    MATH_CONTEXT
            );

            BigDecimal presentValue = cashFlow.totalAmount()
                    .multiply(discountFactor, MATH_CONTEXT);

            weightedTime = weightedTime.add(
                    presentValue.multiply(time, MATH_CONTEXT),
                    MATH_CONTEXT
            );

            BigDecimal convexityFactor = exponent
                    .multiply(
                            exponent.add(BigDecimal.ONE, MATH_CONTEXT),
                            MATH_CONTEXT
                    )
                    .divide(
                            frequency.multiply(
                                    frequency,
                                    MATH_CONTEXT
                            ),
                            MATH_CONTEXT
                    )
                    .divide(
                            discountBase.multiply(
                                    discountBase,
                                    MATH_CONTEXT
                            ),
                            MATH_CONTEXT
                    );

            convexityNumerator = convexityNumerator.add(
                    presentValue.multiply(
                            convexityFactor,
                            MATH_CONTEXT
                    ),
                    MATH_CONTEXT
            );
        }

        BigDecimal macaulayDuration = weightedTime.divide(
                dirtyPrice,
                MATH_CONTEXT
        );

        BigDecimal modifiedDuration = macaulayDuration.divide(
                discountBase,
                MATH_CONTEXT
        );

        BigDecimal convexity = convexityNumerator.divide(
                dirtyPrice,
                MATH_CONTEXT
        );

        BigDecimal bumpedYield = request.marketYield().add(
                ONE_BASIS_POINT,
                MATH_CONTEXT
        );

        BigDecimal bumpedPrice = pricingCalculator.price(
                bond,
                new BondPricingRequest(
                        request.settlementDate(),
                        bumpedYield
                )
        ).dirtyPrice();

        BigDecimal dv01 = dirtyPrice.subtract(
                bumpedPrice,
                MATH_CONTEXT
        );

        return new BondRiskMetrics(
                dirtyPrice,
                macaulayDuration,
                modifiedDuration,
                dv01,
                convexity
        );
    }
}
