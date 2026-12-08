package com.ssg.telcopulse.exception;

import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler(SubscriberNotFoundException.class)
    public ResponseEntity<SubscriberErrorResponse> handleSubscriberNotFoundException(SubscriberNotFoundException ex)
    {
        log.warn("Resource not found {} " ,ex.getMessage());
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

    }

    @ExceptionHandler(AddonPackageNotFoundException.class)
    public ResponseEntity<SubscriberErrorResponse> handleAddonPackageNotFoundException(AddonPackageNotFoundException ex)
    {
        log.warn("Resource not found {} " ,ex.getMessage());
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

    }

    @ExceptionHandler(DuplicateMsisdnException.class)
    public ResponseEntity<SubscriberErrorResponse> handleDuplicateMsisdn(DuplicateMsisdnException ex)
    {
        log.warn("Msisdn already exists for another user ");
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.CONFLICT);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<SubscriberErrorResponse> handleDuplicateUser(DuplicateUserException ex)
    {
        log.warn("User Name already used");
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.CONFLICT);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler({IllegalArgumentException.class,MissingServletRequestParameterException.class})
    public ResponseEntity<SubscriberErrorResponse> handleIllegalArgument(Exception ex)
    {
        log.warn("Invalid Input provided {} " ,ex.getMessage());
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(InvalidSearchParameterException.class)
    public ResponseEntity<SubscriberErrorResponse> handleInvalidParameterException(InvalidSearchParameterException ex)
    {
        log.warn("Invalid search parameter names " ,ex.getMessage());
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<SubscriberErrorResponse> handleBadCredentials(BadCredentialsException ex)
    {
        log.warn("Invalid username or password.User not authenticated"); 
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,List<String>>> handleValidationErrors(MethodArgumentNotValidException ex)
    {
        Map<String,List<String>> errors=new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error->
            {
                String fieldName = ((FieldError)error).getField();
                String errorMessage = error.getDefaultMessage();
                errors.computeIfAbsent(fieldName, key -> new ArrayList<>()).add(errorMessage);
            }
        );
        log.warn("Validation Failed for {}",errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);

    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<SubscriberErrorResponse> handleDisabledException(DisabledException ex) {
        log.warn("Login Exception " ,ex.getMessage());
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.FORBIDDEN);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(RefreshTokenException.class)
    public ResponseEntity<SubscriberErrorResponse> handleRefreshTokenException(RefreshTokenException ex)
    {
        log.warn("Refresh Token Exceptions " ,ex.getMessage());
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<SubscriberErrorResponse> handleAccessDeniedException(AccessDeniedException ex)
    {
        log.warn("Authorization failed " ,ex.getMessage());
        SubscriberErrorResponse error = new SubscriberErrorResponse(ex.getMessage(),HttpStatus.FORBIDDEN);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<SubscriberErrorResponse> handleGeneralExceptions(Exception ex)
    {
        log.error("An unexpected internal error occurred ", ex);
        log.debug("Error class " ,ex.getClass().getName());
        SubscriberErrorResponse error = new SubscriberErrorResponse("An unexpected error occurred.",HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

}
