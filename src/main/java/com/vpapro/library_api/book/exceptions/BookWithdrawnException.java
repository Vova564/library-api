package com.vpapro.library_api.book.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BookWithdrawnException extends ApiException {
    public BookWithdrawnException(Long withdrawnBookId) {
        super(HttpStatus.CONFLICT, "Book with this ISBN is withdrawn, you can restore it using id: " + withdrawnBookId);
    }
}
