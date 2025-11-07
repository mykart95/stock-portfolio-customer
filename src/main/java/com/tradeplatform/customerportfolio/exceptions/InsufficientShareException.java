package com.tradeplatform.customerportfolio.exceptions;

public class InsufficientShareException extends RuntimeException{
    private static final String MESSAGE= "Customer [id=%d] has insufficient shares for the trade.";

    public InsufficientShareException(Integer id){
        super(MESSAGE.formatted(id));
    }
}
