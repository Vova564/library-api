package com.vpapro.library_api.borrow.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BorrowNotFoundException extends ApiException {
    public BorrowNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Book is not borrowed");
    }
}
