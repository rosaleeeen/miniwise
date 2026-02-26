package com.rosaleens.miniwise.api.error;

import com.rosaleens.miniwise.support.exception.IdempotencyMismatchException;
import com.rosaleens.miniwise.support.exception.InsufficientFundsException;
import com.rosaleens.miniwise.support.exception.InvalidReceiverAccountException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({InsufficientFundsException.class})
    public ProblemDetail handleInsufficientFunds(InsufficientFundsException ex, HttpServletRequest request){
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        pd.setProperty("code", "INSUFFICIENT_FUNDS");
        pd.setProperty("path", request.getRequestURI());
        pd.setProperty("timestamp", OffsetDateTime.now());
        return pd;
    }

    @ExceptionHandler({IdempotencyMismatchException.class})
    public ProblemDetail handleIdempotencyMismatch(IdempotencyMismatchException ex, HttpServletRequest request){
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        pd.setProperty("code", "IDEMPOTENCY_MISMATCH");
        pd.setProperty("path", request.getRequestURI());
        pd.setProperty("timestamp", OffsetDateTime.now());
        return pd;
    }

    @ExceptionHandler({InvalidReceiverAccountException.class})
    public ProblemDetail handleInvalidReceiverAccountId(InvalidReceiverAccountException ex, HttpServletRequest request){
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setProperty("code", "INVALID_RECEIVER_ACCOUNT_ID");
        pd.setProperty("path", request.getRequestURI());
        pd.setProperty("timestamp", OffsetDateTime.now());
        return pd;
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest request){
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setProperty("code", "CONSTRAINT_VIOLATION");
        pd.setProperty("path", request.getRequestURI());
        pd.setProperty("timestamp", OffsetDateTime.now());
        return pd;
    }

    @ExceptionHandler({org.springframework.dao.EmptyResultDataAccessException.class})
    public ProblemDetail handleEmptyResult(org.springframework.dao.EmptyResultDataAccessException ex, HttpServletRequest request){
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setProperty("code", "RESOURCE_NOT_FOUND");
        pd.setProperty("path", request.getRequestURI());
        pd.setProperty("timestamp", OffsetDateTime.now());
        return pd;
    }

    @ExceptionHandler({Exception.class})
    public ProblemDetail handleException(Exception ex, HttpServletRequest request){
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        pd.setProperty("code", "INTERNAL_SERVER_ERROR");
        pd.setProperty("path", request.getRequestURI());
        pd.setProperty("timestamp", OffsetDateTime.now());
        return pd;
    }
}
