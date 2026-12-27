package com.vpapro.library_api.book.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class InvalidTotalCopiesException extends ApiException {
    public InvalidTotalCopiesException(int minAllowedCopies) {
        super(HttpStatus.BAD_REQUEST, "Total copies cannot be less than " + minAllowedCopies);
    }
}
