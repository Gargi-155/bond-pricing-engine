
package com.yubi.bondpricing.config;

import com.yubi.bondpricing.demand.DemandElasticityCalculator;
import com.yubi.bondpricing.pricing.BondPricingCalculator;
import com.yubi.bondpricing.pricing.BondRiskCalculator;
import com.yubi.bondpricing.pricing.YieldToMaturityCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class PricingEngineConfigurationTest {

    @Autowired
    private BondPricingCalculator pricingCalculator;

    @Autowired
    private YieldToMaturityCalculator yieldCalculator;

    @Autowired
    private BondRiskCalculator riskCalculator;

    @Autowired
    private DemandElasticityCalculator demandCalculator;

    @Test
    void registersAllCalculationComponents() {
        assertNotNull(pricingCalculator);
        assertNotNull(yieldCalculator);
        assertNotNull(riskCalculator);
        assertNotNull(demandCalculator);
    }
}
