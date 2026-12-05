
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.domain.Bond;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.Objects;

public class YieldToMaturityCalculator {

    private static final MathContext MATH_CONTEXT =
            MathContext.DECIMAL128;

    private static final BigDecimal LOWER_YIELD_BOUND =
            new BigDecimal("-0.99");

    private static final BigDecimal INITIAL_UPPER_YIELD_BOUND =
            new BigDecimal("0.10");

    private static final BigDecimal MAX_UPPER_YIELD_BOUND =
            new BigDecimal("1000");

    private static final BigDecimal PRICE_TOLERANCE =
            new BigDecimal("0.0000000001");

    private static final BigDecimal YIELD_TOLERANCE =
            new BigDecimal("0.000000000001");

    private static final BigDecimal TWO =
            BigDecimal.valueOf(2);

    private static final int MAX_ITERATIONS = 200;

    private final BondPricingCalculator pricingCalculator;

    public YieldToMaturityCalculator(
            BondPricingCalculator pricingCalculator
    ) {
        this.pricingCalculator = Objects.requireNonNull(
                pricingCalculator,
                "Pricing calculator cannot be null"
        );
    }

    public BigDecimal calculate(
            Bond bond,
            LocalDate settlementDate,
            BigDecimal targetDirtyPrice
    ) {
        Objects.requireNonNull(bond, "Bond cannot be null");
        Objects.requireNonNull(
                settlementDate,
                "Settlement date cannot be null"
        );
        Objects.requireNonNull(
                targetDirtyPrice,
                "Target dirty price cannot be null"
        );

        if (targetDirtyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Target dirty price must be greater than zero"
            );
        }

        BigDecimal lowerYield = LOWER_YIELD_BOUND;
        BigDecimal upperYield = INITIAL_UPPER_YIELD_BOUND;

        BigDecimal lowerPrice = priceAtYield(
                bond,
                settlementDate,
                lowerYield
        );

        if (lowerPrice.compareTo(targetDirtyPrice) < 0) {
            throw new IllegalArgumentException(
                    "Target price is outside the supported yield range"
            );
        }

        BigDecimal upperPrice = priceAtYield(
                bond,
                settlementDate,
                upperYield
        );

        while (upperPrice.compareTo(targetDirtyPrice) > 0
                && upperYield.compareTo(MAX_UPPER_YIELD_BOUND) < 0) {

            upperYield = upperYield.multiply(TWO, MATH_CONTEXT)
                    .add(INITIAL_UPPER_YIELD_BOUND, MATH_CONTEXT);

            if (upperYield.compareTo(MAX_UPPER_YIELD_BOUND) > 0) {
                upperYield = MAX_UPPER_YIELD_BOUND;
            }

            upperPrice = priceAtYield(
                    bond,
                    settlementDate,
                    upperYield
            );
        }

        if (upperPrice.compareTo(targetDirtyPrice) > 0) {
            throw new IllegalArgumentException(
                    "Target price is outside the supported yield range"
            );
        }

        if (lowerPrice.compareTo(targetDirtyPrice) == 0) {
            return lowerYield;
        }

        if (upperPrice.compareTo(targetDirtyPrice) == 0) {
            return upperYield;
        }

        for (int iteration = 0;
             iteration < MAX_ITERATIONS;
             iteration++) {

            BigDecimal midYield = lowerYield.add(
                    upperYield,
                    MATH_CONTEXT
            ).divide(TWO, MATH_CONTEXT);

            BigDecimal midPrice = priceAtYield(
                    bond,
                    settlementDate,
                    midYield
            );

            BigDecimal priceDifference = midPrice
                    .subtract(targetDirtyPrice)
                    .abs();

            if (priceDifference.compareTo(PRICE_TOLERANCE) <= 0) {
                return midYield;
            }

            if (upperYield.subtract(lowerYield)
                    .compareTo(YIELD_TOLERANCE) <= 0) {
                return midYield;
            }

            if (midPrice.compareTo(targetDirtyPrice) > 0) {
                lowerYield = midYield;
            } else {
                upperYield = midYield;
            }
        }

        throw new ArithmeticException(
                "Yield calculation did not converge within the iteration limit"
        );
    }

    private BigDecimal priceAtYield(
            Bond bond,
            LocalDate settlementDate,
            BigDecimal yield
    ) {
        BondPricingRequest request = new BondPricingRequest(
                settlementDate,
                yield
        );

        return pricingCalculator.price(bond, request).dirtyPrice();
    }
}
