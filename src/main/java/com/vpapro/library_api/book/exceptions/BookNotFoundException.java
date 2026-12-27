package com.vpapro.library_api.book.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BookNotFoundException extends ApiException {
    public BookNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Book not found");
    }
}
