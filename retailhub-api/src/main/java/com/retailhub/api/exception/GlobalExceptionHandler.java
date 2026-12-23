
package com.retailhub.api.exception;

import com.retailhub.api.response.ApiErrorResponse;
import com.retailhub.domain.exception.BusinessException;
import com.retailhub.domain.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import org.springframework.security.access.AccessDeniedException;
import com.retailhub.application.exception.AuthenticationException;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request
    ) {
        HttpServletRequest servletRequest =
                ((ServletWebRequest) request).getRequest();

        String path = servletRequest.getRequestURI();

        HttpStatus httpStatus = HttpStatus.resolve(statusCode.value());

        String error = httpStatus != null
                ? httpStatus.getReasonPhrase()
                : statusCode.toString();

        if (statusCode.is4xxClientError()) {
            log.warn(
                    "Client request error. Method: {}, URI: {}, Status: {}",
                    servletRequest.getMethod(),
                    path,
                    statusCode.value()
            );
        } else {
            log.error(
                    "Server request error. Method: {}, URI: {}, Status: {}",
                    servletRequest.getMethod(),
                    path,
                    statusCode.value(),
                    exception
            );
        }

        ApiErrorResponse response = new ApiErrorResponse(
                false,
                "The request could not be processed",
                statusCode.value(),
                error,
                path,
                Instant.now()
        );

        return new ResponseEntity<>(
                response,
                headers,
                statusCode
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request
    ) {
        HttpServletRequest servletRequest =
                ((ServletWebRequest) request).getRequest();

        String path = servletRequest.getRequestURI();

        String validationMessage = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .distinct()
                .collect(java.util.stream.Collectors.joining("; "));

        log.warn(
                "Validation failed. Method: {}, URI: {}, Details: {}",
                servletRequest.getMethod(),
                path,
                validationMessage
        );

        ApiErrorResponse response = new ApiErrorResponse(
                false,
                "Validation failed: " + validationMessage,
                statusCode.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                path,
                Instant.now()
        );

        return new ResponseEntity<>(
                response,
                headers,
                statusCode
        );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(
            BusinessException exception,
            HttpServletRequest request
    ) {
        log.warn(
                "Business exception. Method: {}, URI: {}, Message: {}",
                request.getMethod(),
                request.getRequestURI(),
                exception.getMessage()
        );

        ApiErrorResponse response = createErrorResponse(
                exception.getMessage(),
                HttpStatus.CONFLICT,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request
    ) {
        log.warn(
                "Resource not found. Method: {}, URI: {}, Message: {}",
                request.getMethod(),
                request.getRequestURI(),
                exception.getMessage()
        );

        ApiErrorResponse response = createErrorResponse(
                exception.getMessage(),
                HttpStatus.NOT_FOUND,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }


    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            AccessDeniedException exception,
            HttpServletRequest request
    ) {
        log.warn(
                "Access denied. Method: {}, URI: {}",
                request.getMethod(),
                request.getRequestURI()
        );

        ApiErrorResponse response = createErrorResponse(
                "You do not have permission to access this resource",
                HttpStatus.FORBIDDEN,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {
        log.error(
                "Unexpected exception. Method: {}, URI: {}",
                request.getMethod(),
                request.getRequestURI(),
                exception
        );

        ApiErrorResponse response = createErrorResponse(
                "The request could not be processed",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthorizationDenied(
            AuthorizationDeniedException exception,
            HttpServletRequest request
    ) {
        log.warn(
                "Authorization denied. Method: {}, URI: {}",
                request.getMethod(),
                request.getRequestURI()
        );

        ApiErrorResponse response = createErrorResponse(
                "You do not have permission to access this resource",
                HttpStatus.FORBIDDEN,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationException(
            AuthenticationException exception,
            HttpServletRequest request
    ) {
        log.warn(
                "Authentication failed. Method: {}, URI: {}, Message: {}",
                request.getMethod(),
                request.getRequestURI(),
                exception.getMessage()
        );

        ApiErrorResponse response = createErrorResponse(
                exception.getMessage(),
                HttpStatus.UNAUTHORIZED,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException exception,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        ApiErrorResponse response = new ApiErrorResponse(
                false,
                exception.getMessage(),
                status.value(),
                status.getReasonPhrase(),
                request.getRequestURI(),
                Instant.now()
        );


        return ResponseEntity
                .status(status)
                .body(response);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleOptimisticLockingFailure(
            OptimisticLockingFailureException exception,
            HttpServletRequest request
    ) {
        log.warn(
                "Optimistic locking conflict. Method: {}, URI: {}, Message: {}",
                request.getMethod(),
                request.getRequestURI(),
                exception.getMessage()
        );

        ApiErrorResponse response = createErrorResponse(
                "The resource was modified by another transaction. Please retry.",
                HttpStatus.CONFLICT,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        HttpServletRequest servletRequest =
                ((ServletWebRequest) request).getRequest();

        log.warn(
                "Invalid request body. Method: {}, URI: {}",
                servletRequest.getMethod(),
                servletRequest.getRequestURI()
        );

        ApiErrorResponse response = createErrorResponse(
                "Request body is invalid or malformed",
                HttpStatus.BAD_REQUEST,
                servletRequest.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    private ApiErrorResponse createErrorResponse(
            String message,
            HttpStatus status,
            String path
    ) {
        return new ApiErrorResponse(
                false,
                message,
                status.value(),
                status.getReasonPhrase(),
                path,
                Instant.now()
        );
    }
}
