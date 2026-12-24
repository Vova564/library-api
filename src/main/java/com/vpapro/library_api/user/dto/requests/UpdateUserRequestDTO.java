package com.vpapro.library_api.user.dto.requests;

import jakarta.validation.constraints.*;

public record UpdateUserRequestDTO(

        @Size(min = 2, max = 50)
        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        String firstName,

        @Size(min = 2, max = 50)
        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        String lastName,

        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        @Email(message = "Invalid email format")
        String email
) {
}
