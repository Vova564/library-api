package com.vpapro.library_api.borrow.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BookIsNotAvailableException extends ApiException {
    public BookIsNotAvailableException() {
        super(HttpStatus.BAD_REQUEST, "No available amount of this book");
    }
}
