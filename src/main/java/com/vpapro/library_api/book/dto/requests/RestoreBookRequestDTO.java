package com.vpapro.library_api.book.dto.requests;

import jakarta.validation.constraints.Min;

public record RestoreBookRequestDTO(
        @Min(1)
        Integer copiesOnShelf
) {
        public RestoreBookRequestDTO() {
                this(null);
        }
}

