package com.vpapro.library_api.exceptions;

import com.vpapro.library_api.exceptions.responses.ApiValidationErrorResponseDTO;
import com.vpapro.library_api.exceptions.responses.ErrorResponseDTO;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
@Log4j2
class ExceptionsHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ApiValidationErrorResponseDTO handleValidationExceptions(MethodArgumentNotValidException exception) {
        log.warn("Caught MethodArgumentNotValidException: {}", exception.getMessage());
        List<String> message = getErrorsFromException(exception);
        return new ApiValidationErrorResponseDTO(message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDTO handleInvalidRequestBody(HttpMessageNotReadableException exception) {
        log.warn("Caught HttpMessageNotReadableException: {}", exception.getMessage());
        return new ErrorResponseDTO("Invalid input: " + exception.getMostSpecificCause().getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponseDTO> handleApiException(ApiException exception) {
        log.warn("Caught {}: {}", exception.getClass().getSimpleName(), exception.getMessage());
        return ResponseEntity.status(exception.getHttpStatus())
                .body(new ErrorResponseDTO(exception.getMessage(), exception.getHttpStatus()));
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public ErrorResponseDTO handleAccessDeniedException(AccessDeniedException exception) {
        log.warn("Caught AccessDeniedException: {}", exception.getMessage());
        return new ErrorResponseDTO(exception.getMessage(), HttpStatus.FORBIDDEN);
    }

    private List<String> getErrorsFromException(MethodArgumentNotValidException exception) {
        return exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
    }
}
