package com.tradeplatform.customerportfolio.advice;

import com.tradeplatform.customerportfolio.exceptions.CustomerNotFoundException;
import com.tradeplatform.customerportfolio.exceptions.InsufficientBalanceException;
import com.tradeplatform.customerportfolio.exceptions.InsufficientShareException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.net.URI;
import java.util.function.Consumer;

@ControllerAdvice
public class ApplicationExceptionHandler {

    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleException(CustomerNotFoundException ex){

        return build(HttpStatus.NOT_FOUND, ex, problemDetail->{
            problemDetail.setType(URI.create("https://tradeplatform.com/probs/customer-not-found"));
            problemDetail.setTitle("Customer Not Found");
        });
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ProblemDetail handleException(InsufficientBalanceException ex){
        return build(HttpStatus.BAD_REQUEST, ex, problemDetail->{
            problemDetail.setType(URI.create("https://tradeplatform.com/probs/insufficient-balance"));
            problemDetail.setTitle("Insufficient Balance");
        });
    }

    @ExceptionHandler(InsufficientShareException.class)
    public ProblemDetail handleException(InsufficientShareException ex){
        return build(HttpStatus.BAD_REQUEST, ex, problemDetail->{
            problemDetail.setType(URI.create("https://tradeplatform.com/probs/insufficient-shares"));
            problemDetail.setTitle("Insufficient Shares");
        });
    }

    private ProblemDetail build(HttpStatus httpStatus, Exception ex, Consumer<ProblemDetail> consumer) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(httpStatus, ex.getMessage());
        consumer.accept(problemDetail);
        return problemDetail;
    }
}
