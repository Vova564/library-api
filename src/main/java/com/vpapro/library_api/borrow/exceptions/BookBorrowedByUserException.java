package com.vpapro.library_api.borrow.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BookBorrowedByUserException extends ApiException {
    public BookBorrowedByUserException() {
        super(HttpStatus.CONFLICT, "Book already borrowed by user");
    }
}
