package com.jobqueue.api.controller;

import com.jobqueue.api.dto.Response;
import com.jobqueue.api.exception.AppException;
import com.jobqueue.api.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Response<List<String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
                List<String> errors = ex.getBindingResult().getAllErrors()
                                .stream()
                                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                                .collect(Collectors.toList());

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Response.failure(HttpStatus.BAD_REQUEST.value(), "Validation Error", errors));
        }

        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<Response<List<String>>> handleHttpRequestMethodNotSupported(
                        HttpRequestMethodNotSupportedException ex) {
                List<String> details = List.of("Supported Methods: " +
                                Objects.requireNonNull(ex.getSupportedHttpMethods()).toString());

                return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                                .body(Response.failure(HttpStatus.METHOD_NOT_ALLOWED.value(), "HTTP Method Not Allowed",
                                                details));
        }

        @ExceptionHandler(NotFoundException.class)
        public ResponseEntity<Response<String>> handleNotFoundException(NotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(Response.failure(HttpStatus.NOT_FOUND.value(),
                                                "The requested resource was not found.", ex.getMessage()));
        }

        @ExceptionHandler(NoResourceFoundException.class)
        public ResponseEntity<Response<String>> handleNoResourceFoundException(NoResourceFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(Response.failure(HttpStatus.NOT_FOUND.value(), "Resource Not Found",
                                                ex.getMessage()));
        }

        @ExceptionHandler(AppException.class)
        public ResponseEntity<Response<String>> handleAppException(AppException ex) {
                return ResponseEntity.status(ex.getStatus())
                                .body(Response.failure(ex.getStatus().value(), "Request Failed", ex.getMessage()));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<Response<String>> handleAllExceptions(Exception ex) {
                log.error("Exception type: {}", ex.getClass().getName(), ex);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(Response.failure(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                                "Internal Server Error",
                                                "Our server encountered some technical issues. Please try again later."));
        }
}
