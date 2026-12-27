package com.vpapro.library_api.borrow.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class AvailableCopiesExceedTotalException extends ApiException {
    public AvailableCopiesExceedTotalException() {
        super(HttpStatus.BAD_REQUEST, "Available number of books exceed total");
    }
}
