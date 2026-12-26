package com.example.inventory.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        ErrorResponse body = new ErrorResponse(status.value(), status.getReasonPhrase(), message, LocalDateTime.now(), null);
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(WrongParameterException.class)
    public ResponseEntity<ErrorResponse> handlerBadParam(WrongParameterException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(CategoryNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ProductNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }
    @ExceptionHandler(WarehouseNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(WarehouseNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(StockMovementNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(StockMovementNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(StockLowException.class)
    public ResponseEntity<ErrorResponse> lowStockHandle(StockLowException ex){
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }


    @ExceptionHandler(RepeatedCategoryNameException.class)
    public ResponseEntity<ErrorResponse> handleRepeatedName(RepeatedCategoryNameException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(RepeatedWarehouseNameException.class)
    public ResponseEntity<ErrorResponse> handleRepeatedName(RepeatedWarehouseNameException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(RepeatedUserNameException.class)
    public ResponseEntity<ErrorResponse> usernameRepeatedHandler(RepeatedUserNameException ex)
    {return build(HttpStatus.CONFLICT, ex.getMessage());}


    @ExceptionHandler(RepeatedProductNameException.class)
    public ResponseEntity<ErrorResponse> handleRepeatedName(RepeatedProductNameException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldErrors : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldErrors.getField(), fieldErrors.getDefaultMessage());
        }
        ErrorResponse response = new ErrorResponse(HttpStatus.BAD_REQUEST.value(),HttpStatus.BAD_REQUEST.getReasonPhrase()," user input is not valid", LocalDateTime.now(), errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleBadBody(HttpMessageNotReadableException ex) {

        return build(HttpStatus.BAD_REQUEST, "User input is not acceptable");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> uniqueHandler(DataIntegrityViolationException ex) {
        return build(HttpStatus.CONFLICT, " Data integrity violation: duplicate value or invalid reference");

    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleBadParam(MethodArgumentTypeMismatchException ex) {

        return build(HttpStatus.BAD_REQUEST, "User request is not acceptable");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex){
        return build(HttpStatus.NOT_FOUND, "request not found");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleNotSupportHttpRequest(HttpRequestMethodNotSupportedException ex){
        return build(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage());
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleDefault(Exception ex) {
        log.error("unexpected error ", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "something went wrong");
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex){
        return build(HttpStatus.UNAUTHORIZED,"invalid username or password");
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ErrorResponse> handleRefreshToken(InvalidRefreshTokenException ex){
        return build(HttpStatus.UNAUTHORIZED,ex.getMessage());
    }
}
