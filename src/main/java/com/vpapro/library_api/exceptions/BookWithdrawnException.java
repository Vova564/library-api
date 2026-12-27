package com.vpapro.library_api.exceptions;

public class BookWithdrawnException extends RuntimeException {
    public BookWithdrawnException(Long withdrawnBookId) {
        super("Book with this ISBN is withdrawn, you can restore it using id: " + withdrawnBookId);
    }
}
