package com.tradeplatform.customerportfolio.service;

import com.tradeplatform.customerportfolio.dto.CustomerInfo;
import com.tradeplatform.customerportfolio.entity.Customer;
import com.tradeplatform.customerportfolio.exceptions.ApplicationExceptions;
import com.tradeplatform.customerportfolio.mapper.EntityDtoMapper;
import com.tradeplatform.customerportfolio.repository.CustomerRepository;
import com.tradeplatform.customerportfolio.repository.PortfolioItemRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PortfolioItemRepository portfolioItemRepository;

    public CustomerService(CustomerRepository customerRepository, PortfolioItemRepository portfolioItemRepository) {
        this.customerRepository = customerRepository;
        this.portfolioItemRepository = portfolioItemRepository;
    }


    public Mono<CustomerInfo> getCustomerInformation(Integer id){
        return this.customerRepository.findById(id)
                .switchIfEmpty(ApplicationExceptions.customerNotFound(id))
                .flatMap(this::buildCustomerInformation);

    }

    private Mono<CustomerInfo> buildCustomerInformation(Customer customer) {
        return this.portfolioItemRepository.findAllByCustomerId(customer.getId())
                .collectList()
                .map(list-> EntityDtoMapper.toCustomerInformation(customer, list));
    }
}
