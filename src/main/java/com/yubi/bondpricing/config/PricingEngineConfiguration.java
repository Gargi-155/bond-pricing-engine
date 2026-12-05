
package com.yubi.bondpricing.config;

import com.yubi.bondpricing.calculator.DayCountCalculator;
import com.yubi.bondpricing.cashflow.CashFlowGenerator;
import com.yubi.bondpricing.demand.DemandElasticityCalculator;
import com.yubi.bondpricing.pricing.BondPricingCalculator;
import com.yubi.bondpricing.pricing.BondRiskCalculator;
import com.yubi.bondpricing.pricing.YieldToMaturityCalculator;
import com.yubi.bondpricing.schedule.CouponScheduleGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PricingEngineConfiguration {

    @Bean
    public CouponScheduleGenerator couponScheduleGenerator() {
        return new CouponScheduleGenerator();
    }

    @Bean
    public DayCountCalculator dayCountCalculator() {
        return new DayCountCalculator();
    }

    @Bean
    public CashFlowGenerator cashFlowGenerator(
            CouponScheduleGenerator scheduleGenerator,
            DayCountCalculator dayCountCalculator
    ) {
        return new CashFlowGenerator(
                scheduleGenerator,
                dayCountCalculator
        );
    }

    @Bean
    public BondPricingCalculator bondPricingCalculator(
            CashFlowGenerator cashFlowGenerator,
            CouponScheduleGenerator scheduleGenerator,
            DayCountCalculator dayCountCalculator
    ) {
        return new BondPricingCalculator(
                cashFlowGenerator,
                scheduleGenerator,
                dayCountCalculator
        );
    }

    @Bean
    public YieldToMaturityCalculator yieldToMaturityCalculator(
            BondPricingCalculator pricingCalculator
    ) {
        return new YieldToMaturityCalculator(pricingCalculator);
    }

    @Bean
    public BondRiskCalculator bondRiskCalculator(
            BondPricingCalculator pricingCalculator,
            CashFlowGenerator cashFlowGenerator,
            DayCountCalculator dayCountCalculator
    ) {
        return new BondRiskCalculator(
                pricingCalculator,
                cashFlowGenerator,
                dayCountCalculator
        );
    }

    @Bean
    public DemandElasticityCalculator demandElasticityCalculator() {
        return new DemandElasticityCalculator();
    }
}
