package com.tradeplatform.customerportfolio.mapper;

import com.tradeplatform.customerportfolio.domain.Ticker;
import com.tradeplatform.customerportfolio.dto.CustomerInfo;
import com.tradeplatform.customerportfolio.dto.Holding;
import com.tradeplatform.customerportfolio.dto.StockTradeRequest;
import com.tradeplatform.customerportfolio.dto.StockTradeResponse;
import com.tradeplatform.customerportfolio.entity.Customer;
import com.tradeplatform.customerportfolio.entity.PortfolioItem;

import java.util.List;

public class EntityDtoMapper {
    public static CustomerInfo toCustomerInformation(Customer customer, List<PortfolioItem> items){
        List<Holding> holdings = items.stream().map(i -> new Holding(i.getTicker(), i.getQuantity())).toList();
        return  new CustomerInfo(
                customer.getId(),
                customer.getName(),
                customer.getBalance(),
                holdings
        );
    }

    public static PortfolioItem toPortfolioItem(Integer customerId, Ticker ticker){
         PortfolioItem item = new PortfolioItem();
         item.setCustomerId(customerId);
         item.setTicker(ticker);
         item.setQuantity(0);
         return item;
    }

    public static StockTradeResponse toStockTradeResponse(StockTradeRequest request, Integer customerId, Integer balance){
        return new StockTradeResponse(
                customerId,
                request.ticker(),
                request.price(),
                request.quantity(),
                request.action(),
                request.totalAmount(),
                balance
        );
    }
}
