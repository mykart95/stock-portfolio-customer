package com.tradeplatform.customerportfolio.exceptions;

public class InsufficientBalanceException extends RuntimeException{
    private static final String MESSAGE= "Customer [id=%d] has insufficient balance for the trade.";
    public InsufficientBalanceException(Integer customerId){
        super(MESSAGE.formatted(customerId));
    }
}
