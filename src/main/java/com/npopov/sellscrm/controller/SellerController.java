package com.npopov.sellscrm.controller;

import com.npopov.sellscrm.dto.seller.BestPeriodRequest;
import com.npopov.sellscrm.dto.seller.BestPeriodResponse;
import com.npopov.sellscrm.dto.seller.BestSellerRequest;
import com.npopov.sellscrm.dto.seller.BestSellerResponse;
import com.npopov.sellscrm.dto.seller.SellerCreateRequest;
import com.npopov.sellscrm.dto.seller.SellerResponse;
import com.npopov.sellscrm.dto.seller.SellersBelowSumRequest;
import com.npopov.sellscrm.dto.seller.SellersBelowSumResponse;
import com.npopov.sellscrm.service.seller.SellerAnalyticsService;
import com.npopov.sellscrm.service.seller.SellerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/seller")
public class SellerController {

    private final SellerService sellerService;
    private final SellerAnalyticsService sellerAnalyticsService;

    public SellerController(SellerService sellerService, SellerAnalyticsService sellerAnalyticsService) {
        this.sellerService = sellerService;
        this.sellerAnalyticsService = sellerAnalyticsService;
    }

    @GetMapping("/")
    public List<SellerResponse> getSellers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return sellerService.getPaginated(page, size);
    }

    @GetMapping("/{id}")
    public SellerResponse getSellerById(@PathVariable Long id) {
        return sellerService.getById(id);
    }

    @PostMapping
    public SellerResponse createSeller(@Valid @RequestBody SellerCreateRequest request) {
        return sellerService.create(request);
    }

    @PutMapping("/{id}")
    public SellerResponse updateSeller(@PathVariable Long id, @Valid @RequestBody SellerCreateRequest request) {
        return sellerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateSellerById(@PathVariable Long id) {
        sellerService.deactivateById(id);
    }

    @RequestMapping("/best")
    public BestSellerResponse getBestSeller(@Valid @RequestBody BestSellerRequest request) {
        return sellerAnalyticsService.getBest(request.period(), request.startDateTime());
    }

    @GetMapping("/below-sum")
    public List<SellersBelowSumResponse> getSellersBelowSum(@Valid @RequestBody SellersBelowSumRequest request) {
        return sellerAnalyticsService.getSellersBelowSum(request.minSum(), request.startDate(), request.endDate());
    }

    @GetMapping("/{id}/best-period")
    public BestPeriodResponse getBestPeriod(@PathVariable Long id, @Valid @RequestBody BestPeriodRequest request) {
        return sellerAnalyticsService.getBestPeriodById(id, request.periodDays());
    }
}
