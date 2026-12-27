package com.vpapro.library_api.exceptions;

public class BookNotWithdrawnException extends RuntimeException {
    public BookNotWithdrawnException() {
        super("Book is not withdrawn");
    }
}
