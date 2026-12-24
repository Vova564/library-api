package com.vpapro.library_api.book.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateBookRequestDTO(

        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        String title,

        @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        @Size(max = 100)
        String author,

        @Min(1)
        Integer totalCopies
) {
}
