package com.vpapro.library_api.user.exceptions;

import com.vpapro.library_api.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class UserAlreadyExistException extends ApiException {
    public UserAlreadyExistException() {
        super(HttpStatus.CONFLICT, "The user with this email already exists");
    }
}
