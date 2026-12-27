package com.vpapro.library_api.book.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BookAlreadyExistException extends ApiException {
    public BookAlreadyExistException() {
        super(HttpStatus.CONFLICT, "The book with this ISBN already exists");
    }
}
