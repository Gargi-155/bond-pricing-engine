
package com.yubi.bondpricing.demand;

import com.yubi.bondpricing.calculator.DecimalMath;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;

public class DemandElasticityCalculator {

    private static final MathContext MATH_CONTEXT =
            MathContext.DECIMAL128;

    public DemandEstimate estimate(DemandElasticityRequest request) {
        Objects.requireNonNull(request, "Request cannot be null");

        BigDecimal priceRatio = request.proposedPrice().divide(
                request.referencePrice(),
                MATH_CONTEXT
        );

        BigDecimal demandMultiplier = DecimalMath.pow(
                priceRatio,
                request.elasticity(),
                MATH_CONTEXT
        );

        BigDecimal estimatedDemand = request.referenceDemand().multiply(
                demandMultiplier,
                MATH_CONTEXT
        );

        BigDecimal percentageChange = estimatedDemand
                .subtract(request.referenceDemand(), MATH_CONTEXT)
                .divide(request.referenceDemand(), MATH_CONTEXT);

        return new DemandEstimate(
                request.referenceDemand(),
                estimatedDemand,
                percentageChange
        );
    }
}
