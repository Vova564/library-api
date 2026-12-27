package com.vpapro.library_api.book;

import com.vpapro.library_api.book.dto.requests.CreateBookRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BookMapperTests {

    private final BookMapper mapper = new BookMapper();

    private CreateBookRequestDTO dto;

    @BeforeEach
    void setUp() {
        dto = new CreateBookRequestDTO("Book", "Author", "123", 5);
    }

    @Test
    void mapFromCreateBookRequestDTOToBookEntity_whenBookIsCreated_setsAllCopiesAsAvailable() {
        BookEntity book = mapper.mapFromCreateBookRequestDTOToBookEntity(dto);

        assertThat(book.getTotalCopies()).isEqualTo(5);
        assertThat(book.getAvailableCopies()).isEqualTo(5);
    }
}
