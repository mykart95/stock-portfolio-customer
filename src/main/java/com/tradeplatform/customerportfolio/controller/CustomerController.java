package com.tradeplatform.customerportfolio.controller;

import com.tradeplatform.customerportfolio.dto.CustomerInfo;
import com.tradeplatform.customerportfolio.dto.StockTradeRequest;
import com.tradeplatform.customerportfolio.dto.StockTradeResponse;
import com.tradeplatform.customerportfolio.service.CustomerService;
import com.tradeplatform.customerportfolio.service.TradeService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final TradeService tradeService;

    public CustomerController(CustomerService customerService, TradeService tradeService) {
        this.customerService = customerService;
        this.tradeService = tradeService;
    }

    @GetMapping("/{id}")
    public Mono<CustomerInfo> getCustomerInformation(@PathVariable Integer id){
        return this.customerService.getCustomerInformation(id);
    }

    @PostMapping("/{customerId}/trade")
    public Mono<StockTradeResponse> trade(@PathVariable Integer customerId, @RequestBody Mono<StockTradeRequest> mono){
        return mono.flatMap(request -> this.tradeService.executeTrade(customerId, request));
    }
}
