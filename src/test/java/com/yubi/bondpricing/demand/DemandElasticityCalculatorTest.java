
package com.yubi.bondpricing.demand;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DemandElasticityCalculatorTest {

    private static final BigDecimal TOLERANCE =
            new BigDecimal("0.00000000001");

    private final DemandElasticityCalculator calculator =
            new DemandElasticityCalculator();

    @Test
    void calculatesDemandForTenPercentPriceIncrease() {
        DemandEstimate result = calculator.estimate(
                new DemandElasticityRequest(
                        new BigDecimal("100"),
                        new BigDecimal("110"),
                        new BigDecimal("1000"),
                        new BigDecimal("-1")
                )
        );

        assertClose(
                new BigDecimal("909.0909090909090909090909090909090909"),
                result.estimatedDemand()
        );

        assertClose(
                new BigDecimal("-0.0909090909090909090909090909090909"),
                result.percentageChange()
        );
    }

    @Test
    void calculatesDemandForTenPercentPriceDecrease() {
        DemandEstimate result = calculator.estimate(
                new DemandElasticityRequest(
                        new BigDecimal("100"),
                        new BigDecimal("90"),
                        new BigDecimal("1000"),
                        new BigDecimal("-1")
                )
        );

        assertClose(
                new BigDecimal("1111.111111111111111111111111111111111"),
                result.estimatedDemand()
        );
    }

    @Test
    void demandRemainsUnchangedWhenPriceDoesNotChange() {
        DemandEstimate result = calculator.estimate(
                new DemandElasticityRequest(
                        new BigDecimal("100"),
                        new BigDecimal("100"),
                        new BigDecimal("1000"),
                        new BigDecimal("-1.5")
                )
        );

        assertEquals(
                0,
                result.estimatedDemand().compareTo(
                        new BigDecimal("1000")
                )
        );

        assertEquals(
                0,
                result.percentageChange().compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void zeroElasticityProducesConstantDemand() {
        DemandEstimate result = calculator.estimate(
                new DemandElasticityRequest(
                        new BigDecimal("100"),
                        new BigDecimal("150"),
                        new BigDecimal("1000"),
                        BigDecimal.ZERO
                )
        );

        assertEquals(
                0,
                result.estimatedDemand().compareTo(
                        new BigDecimal("1000")
                )
        );
    }

    @Test
    void greaterPriceIncreaseProducesLowerDemand() {
        DemandEstimate smallerIncrease = calculator.estimate(
                new DemandElasticityRequest(
                        new BigDecimal("100"),
                        new BigDecimal("110"),
                        new BigDecimal("1000"),
                        new BigDecimal("-1")
                )
        );

        DemandEstimate largerIncrease = calculator.estimate(
                new DemandElasticityRequest(
                        new BigDecimal("100"),
                        new BigDecimal("120"),
                        new BigDecimal("1000"),
                        new BigDecimal("-1")
                )
        );

        assertTrue(
                largerIncrease.estimatedDemand()
                        .compareTo(smallerIncrease.estimatedDemand()) < 0
        );
    }

    @Test
    void rejectsNonPositiveReferencePrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DemandElasticityRequest(
                        BigDecimal.ZERO,
                        new BigDecimal("100"),
                        new BigDecimal("1000"),
                        new BigDecimal("-1")
                )
        );
    }

    @Test
    void rejectsNonPositiveProposedPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DemandElasticityRequest(
                        new BigDecimal("100"),
                        BigDecimal.ZERO,
                        new BigDecimal("1000"),
                        new BigDecimal("-1")
                )
        );
    }

    @Test
    void rejectsNonPositiveReferenceDemand() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DemandElasticityRequest(
                        new BigDecimal("100"),
                        new BigDecimal("110"),
                        BigDecimal.ZERO,
                        new BigDecimal("-1")
                )
        );
    }

    @Test
    void rejectsPositiveElasticity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DemandElasticityRequest(
                        new BigDecimal("100"),
                        new BigDecimal("110"),
                        new BigDecimal("1000"),
                        new BigDecimal("1")
                )
        );
    }

    private void assertClose(
            BigDecimal expected,
            BigDecimal actual
    ) {
        BigDecimal difference = expected.subtract(actual).abs();

        assertTrue(
                difference.compareTo(TOLERANCE) < 0,
                () -> "Expected " + expected
                        + " but got " + actual
                        + ". Difference: " + difference
        );
    }
}
