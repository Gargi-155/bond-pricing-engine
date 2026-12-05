
package com.yubi.bondpricing.api;

import com.yubi.bondpricing.api.dto.BondPricingApiRequest;
import com.yubi.bondpricing.api.dto.BondPricingApiResponse;
import com.yubi.bondpricing.api.dto.BondRiskApiRequest;
import com.yubi.bondpricing.api.dto.BondRiskApiResponse;
import com.yubi.bondpricing.api.dto.BondYieldApiRequest;
import com.yubi.bondpricing.api.dto.BondYieldApiResponse;
import com.yubi.bondpricing.api.dto.DemandElasticityApiRequest;
import com.yubi.bondpricing.api.dto.DemandElasticityApiResponse;
import com.yubi.bondpricing.service.BondPricingService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bonds")
public class BondPricingController {

    private final BondPricingService pricingService;

    public BondPricingController(BondPricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/price")
    public ResponseEntity<BondPricingApiResponse> price(
            @Valid @RequestBody BondPricingApiRequest request
    ) {
        return ResponseEntity.ok(pricingService.price(request));
    }

    @PostMapping("/yield")
    public ResponseEntity<BondYieldApiResponse> calculateYield(
            @Valid @RequestBody BondYieldApiRequest request
    ) {
        return ResponseEntity.ok(
                pricingService.calculateYield(request)
        );
    }

    @PostMapping("/risk")
    public ResponseEntity<BondRiskApiResponse> calculateRisk(
            @Valid @RequestBody BondRiskApiRequest request
    ) {
        return ResponseEntity.ok(
                pricingService.calculateRisk(request)
        );
    }

    @PostMapping("/demand-elasticity")
    public ResponseEntity<DemandElasticityApiResponse> estimateDemand(
            @Valid @RequestBody DemandElasticityApiRequest request
    ) {
        return ResponseEntity.ok(
                pricingService.estimateDemand(request)
        );
    }
}
