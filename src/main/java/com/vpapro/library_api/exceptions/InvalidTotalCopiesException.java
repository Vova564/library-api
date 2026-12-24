package com.vpapro.library_api.exceptions;

public class InvalidTotalCopiesException extends RuntimeException {
    public InvalidTotalCopiesException(int minAllowedCopies) {
        super("Total copies cannot be less than " + minAllowedCopies);
    }
}
