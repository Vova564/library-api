package com.vpapro.library_api.book.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BookNotWithdrawnException extends ApiException {
    public BookNotWithdrawnException() {
        super(HttpStatus.CONFLICT, "Book is not withdrawn");
    }
}
