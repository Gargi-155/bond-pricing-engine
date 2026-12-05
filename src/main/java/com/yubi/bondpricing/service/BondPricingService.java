package com.yubi.bondpricing.service;

import com.yubi.bondpricing.api.dto.BondPricingApiRequest;
import com.yubi.bondpricing.api.dto.BondPricingApiResponse;
import com.yubi.bondpricing.api.dto.BondRiskApiRequest;
import com.yubi.bondpricing.api.dto.BondRiskApiResponse;
import com.yubi.bondpricing.api.dto.BondYieldApiRequest;
import com.yubi.bondpricing.api.dto.BondYieldApiResponse;
import com.yubi.bondpricing.api.dto.DemandElasticityApiRequest;
import com.yubi.bondpricing.api.dto.DemandElasticityApiResponse;
import com.yubi.bondpricing.demand.DemandElasticityCalculator;
import com.yubi.bondpricing.demand.DemandElasticityRequest;
import com.yubi.bondpricing.demand.DemandEstimate;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.pricing.BondPricingCalculator;
import com.yubi.bondpricing.pricing.BondPricingRequest;
import com.yubi.bondpricing.pricing.BondPrice;
import com.yubi.bondpricing.pricing.BondRiskCalculator;
import com.yubi.bondpricing.pricing.BondRiskMetrics;
import com.yubi.bondpricing.pricing.YieldToMaturityCalculator;

import java.math.BigDecimal;
import java.util.Objects;

import org.springframework.stereotype.Service;

@Service
public class BondPricingService {

    private final BondPricingCalculator pricingCalculator;
    private final YieldToMaturityCalculator yieldCalculator;
    private final BondRiskCalculator riskCalculator;
    private final DemandElasticityCalculator demandCalculator;

    public BondPricingService(
            BondPricingCalculator pricingCalculator,
            YieldToMaturityCalculator yieldCalculator,
            BondRiskCalculator riskCalculator,
            DemandElasticityCalculator demandCalculator
    ) {
        this.pricingCalculator = Objects.requireNonNull(pricingCalculator);
        this.yieldCalculator = Objects.requireNonNull(yieldCalculator);
        this.riskCalculator = Objects.requireNonNull(riskCalculator);
        this.demandCalculator = Objects.requireNonNull(demandCalculator);
    }

    public BondPricingApiResponse price(BondPricingApiRequest request) {
        Bond bond = new Bond(
                request.faceValue(),
                request.couponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention(),
                request.couponConvention()
        );

        BondPrice result = pricingCalculator.price(
                bond,
                new BondPricingRequest(
                        request.settlementDate(),
                        request.marketYield()
                )
        );

        return new BondPricingApiResponse(
                result.settlementDate(),
                result.dirtyPrice(),
                result.accruedInterest(),
                result.cleanPrice()
        );
    }

    public BondYieldApiResponse calculateYield(BondYieldApiRequest request) {
        Bond bond = new Bond(
                request.faceValue(),
                request.couponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention(),
                request.couponConvention()
        );

        BigDecimal yield = yieldCalculator.calculate(
                bond,
                request.settlementDate(),
                request.targetDirtyPrice()
        );

        return new BondYieldApiResponse(
                request.settlementDate(),
                request.targetDirtyPrice(),
                yield
        );
    }

    public BondRiskApiResponse calculateRisk(BondRiskApiRequest request) {
        Bond bond = new Bond(
                request.faceValue(),
                request.couponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention(),
                request.couponConvention()
        );

        BondPricingRequest pricingRequest = new BondPricingRequest(
                request.settlementDate(),
                request.marketYield()
        );

        BondRiskMetrics result = riskCalculator.calculate(
                bond,
                pricingRequest
        );

        return new BondRiskApiResponse(
                request.settlementDate(),
                result.dirtyPrice(),
                result.macaulayDurationYears(),
                result.modifiedDurationYears(),
                result.dv01(),
                result.convexity()
        );
    }

    public DemandElasticityApiResponse estimateDemand(
            DemandElasticityApiRequest request
    ) {
        DemandEstimate result = demandCalculator.estimate(
                new DemandElasticityRequest(
                        request.referencePrice(),
                        request.proposedPrice(),
                        request.referenceDemand(),
                        request.elasticity()
                )
        );

        return new DemandElasticityApiResponse(
                result.referenceDemand(),
                result.estimatedDemand(),
                result.percentageChange()
        );
    }
}