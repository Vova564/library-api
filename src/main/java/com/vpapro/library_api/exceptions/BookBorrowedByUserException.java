package com.vpapro.library_api.exceptions;

public class BookBorrowedByUserException extends RuntimeException {
    public BookBorrowedByUserException() {
        super("Book already borrowed by user");
    }
}
