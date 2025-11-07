package com.tradeplatform.customerportfolio.service;

import com.tradeplatform.customerportfolio.dto.StockTradeRequest;
import com.tradeplatform.customerportfolio.dto.StockTradeResponse;
import com.tradeplatform.customerportfolio.entity.Customer;
import com.tradeplatform.customerportfolio.entity.PortfolioItem;
import com.tradeplatform.customerportfolio.exceptions.ApplicationExceptions;
import com.tradeplatform.customerportfolio.mapper.EntityDtoMapper;
import com.tradeplatform.customerportfolio.repository.CustomerRepository;
import com.tradeplatform.customerportfolio.repository.PortfolioItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
public class TradeService {

    private final CustomerRepository customerRepository;
    private final PortfolioItemRepository portfolioItemRepository;

    public TradeService(CustomerRepository customerRepository, PortfolioItemRepository portfolioItemRepository) {
        this.customerRepository = customerRepository;
        this.portfolioItemRepository = portfolioItemRepository;
    }

    @Transactional
    public Mono<StockTradeResponse> executeTrade(Integer customerId, StockTradeRequest request){
        return switch (request.action()){
            case BUY -> this.executeBuyStock(customerId, request);
            case SELL -> this.executeSellStock(customerId, request);
        };
    }

    private Mono<StockTradeResponse> executeBuyStock(Integer customerId, StockTradeRequest request) {
        Mono<Customer> customerMono = this.customerRepository.findById(customerId)
                 .switchIfEmpty(ApplicationExceptions.customerNotFound(customerId))
                .filter(cust -> cust.getBalance() >= request.totalAmount())
                .switchIfEmpty(ApplicationExceptions.insufficientBalance(customerId));

        Mono<PortfolioItem> portfolioItemMono = this.portfolioItemRepository.findByCustomerIdAndTicker(customerId, request.ticker())
                .defaultIfEmpty(EntityDtoMapper.toPortfolioItem(customerId, request.ticker()));
        return customerMono.zipWhen(customer -> portfolioItemMono)
                .flatMap(t->this.executeBuy(t.getT1(), t.getT2(), request));
    }

    private Mono<StockTradeResponse> executeBuy(Customer customer, PortfolioItem portfolioItem, StockTradeRequest request) {
      customer.setBalance(customer.getBalance()-request.totalAmount());
      portfolioItem.setQuantity(portfolioItem.getQuantity()+ request.quantity());
        return this.saveAndBuildResponse(customer, portfolioItem, request);
    }

    private Mono<StockTradeResponse> executeSellStock(Integer customerId, StockTradeRequest request) {
        Mono<Customer> customerMono = this.customerRepository.findById(customerId)
                .switchIfEmpty(ApplicationExceptions.customerNotFound(customerId));

        Mono<PortfolioItem> portfolioItemMono = this.portfolioItemRepository.findByCustomerIdAndTicker(customerId, request.ticker())
                .filter(item->item.getQuantity()>=request.quantity())
                .switchIfEmpty(ApplicationExceptions.insufficientShares(customerId));

        return customerMono.zipWhen(customer -> portfolioItemMono)
                .flatMap(t->this.executeSell(t.getT1(), t.getT2(), request));
    }

    private Mono<StockTradeResponse> executeSell(Customer customer, PortfolioItem portfolioItem, StockTradeRequest request) {
        customer.setBalance(customer.getBalance()+request.totalAmount());
        portfolioItem.setQuantity(portfolioItem.getQuantity()- request.quantity());
        return this.saveAndBuildResponse(customer, portfolioItem, request);

    }

    private Mono<StockTradeResponse> saveAndBuildResponse(Customer customer, PortfolioItem portfolioItem, StockTradeRequest request) {
        StockTradeResponse stockTradeResponse = EntityDtoMapper.toStockTradeResponse(request, customer.getId(), customer.getBalance());
        return Mono.zip(this.customerRepository.save(customer),this.portfolioItemRepository.save(portfolioItem))
//                .map(tuple -> stockTradeResponse);
                .thenReturn(stockTradeResponse);
    }
    }
