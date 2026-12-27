package com.vpapro.library_api.book;

import com.vpapro.library_api.book.dto.requests.CreateBookRequestDTO;
import com.vpapro.library_api.book.dto.requests.RestoreBookRequestDTO;
import com.vpapro.library_api.book.dto.requests.UpdateBookRequestDTO;
import com.vpapro.library_api.book.exceptions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTests {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper mapper;

    @InjectMocks
    private BookService bookService;

    private BookEntity book;

    @BeforeEach
    void setUp() {
        book = BookEntity.builder()
                .id(1L)
                .title("Book")
                .author("Author")
                .isbn("123")
                .totalCopies(5)
                .availableCopies(3)
                .withdrawn(false)
                .build();
    }

    @Test
    void findBook_whenBookExists_returnsBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookEntity result = bookService.findBook(1L);
        assertThat(result).isEqualTo(book);
    }

    @Test
    void findBook_whenBookNotFound_throwsException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.findBook(1L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void findActiveBook_whenBookExistsAndIsActive_returnsBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookEntity result = bookService.findActiveBook(1L);
        assertThat(result).isEqualTo(book);
        assertThat(book.isWithdrawn()).isFalse();
    }

    @Test
    void findActiveBook_whenBookNotActive_throwsException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        book.setWithdrawn(true);

        assertThatThrownBy(() -> bookService.findActiveBook(1L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void addBook_whenIsbnNotExists_returnsBook() {
        CreateBookRequestDTO dto = new CreateBookRequestDTO("Book", "Author", "123", 5);

        when(bookRepository.findByIsbn("123")).thenReturn(Optional.empty());
        when(mapper.mapFromCreateBookRequestDTOToBookEntity(dto)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.addBook(dto);
        assertThat(result).isEqualTo(book);
    }

    @Test
    void addBook_whenIsbnExistsAndBookIsNotWithdrawn_throwsBookAlreadyExistException() {
        CreateBookRequestDTO dto = new CreateBookRequestDTO("Book", "Author", "123", 5);

        when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> bookService.addBook(dto))
                .isInstanceOf(BookAlreadyExistException.class);
    }

    @Test
    void addBook_whenIsbnExistsAndBookIsWithdrawn_throwsBookWithdrawnException() {
        CreateBookRequestDTO dto = new CreateBookRequestDTO("Book", "Author", "123", 5);

        when(bookRepository.findByIsbn("123")).thenReturn(Optional.of(book));
        book.setWithdrawn(true);

        assertThatThrownBy(() -> bookService.addBook(dto))
                .isInstanceOf(BookWithdrawnException.class);
    }

    @Test
    void updateBook_whenAllFieldsProvided_updatesAllFields() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO("New Book", "New Author", 10);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.updateBook(1L, dto);

        assertThat(result.getTitle()).isEqualTo("New Book");
        assertThat(result.getAuthor()).isEqualTo("New Author");
        assertThat(result.getTotalCopies()).isEqualTo(10);
    }

    @Test
    void updateBook_whenTitleFieldProvided_updatesTitleOnly() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO("New Book", null, null);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.updateBook(1L, dto);

        assertThat(result.getTitle()).isEqualTo("New Book");
        assertThat(result.getAuthor()).isEqualTo("Author");
        assertThat(result.getTotalCopies()).isEqualTo(5);
    }

    @Test
    void updateBook_whenAuthorFieldProvided_updatesAuthorOnly() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, "New Author", null);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.updateBook(1L, dto);

        assertThat(result.getTitle()).isEqualTo("Book");
        assertThat(result.getAuthor()).isEqualTo("New Author");
        assertThat(result.getTotalCopies()).isEqualTo(5);
    }

    @Test
    void updateBook_whenTotalCopiesFieldProvided_updatesTotalCopiesOnly() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, null, 10);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.updateBook(1L, dto);

        assertThat(result.getTitle()).isEqualTo("Book");
        assertThat(result.getAuthor()).isEqualTo("Author");
        assertThat(result.getTotalCopies()).isEqualTo(10);
        assertThat(result.getAvailableCopies()).isEqualTo(8);
    }

    @Test
    void updateBook_whenTotalCopiesDecreased_decreasesAvailableCopies() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, null, 4);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.updateBook(1L, dto);

        assertThat(result.getTotalCopies()).isEqualTo(4);
        assertThat(result.getAvailableCopies()).isEqualTo(2);
    }

    @Test
    void updateBook_whenTotalCopiesEqualToBorrowed_setsAvailableCopiesToZero() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, null, 2);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.updateBook(1L, dto);

        assertThat(result.getTotalCopies()).isEqualTo(2);
        assertThat(result.getAvailableCopies()).isEqualTo(0);
    }

    @Test
    void updateBook_whenTotalCopiesDecreasedAndNothingBorrowed_keepsAllCopiesAvailable() {
        book.setAvailableCopies(5);
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, null, 4);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.updateBook(1L, dto);

        assertThat(result.getTotalCopies()).isEqualTo(4);
        assertThat(result.getAvailableCopies()).isEqualTo(4);
    }

    @Test
    void updateBook_whenNoFieldsProvided_updatesNothing() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, null, null);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        BookEntity result = bookService.updateBook(1L, dto);

        assertThat(result.getTitle()).isEqualTo("Book");
        assertThat(result.getAuthor()).isEqualTo("Author");
        assertThat(result.getTotalCopies()).isEqualTo(5);
    }

    @Test
    void updateBook_whenTotalCopiesLessThanBorrowed_throwsException() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, null, 1);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> bookService.updateBook(1L, dto))
                .isInstanceOf(InvalidTotalCopiesException.class);
    }

    @Test
    void updateBook_whenTotalCopiesLessThanZero_throwsException() {
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, null, -1);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> bookService.updateBook(1L, dto))
                .isInstanceOf(InvalidTotalCopiesException.class);
    }

    @Test
    void updateBook_whenTotalCopiesIsZeroAndNothingBorrowed_throwsException() {
        book.setAvailableCopies(5);
        UpdateBookRequestDTO dto = new UpdateBookRequestDTO(null, null, 0);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> bookService.updateBook(1L, dto))
                .isInstanceOf(InvalidTotalCopiesException.class);
    }

    @Test
    void deleteBook_whenBookIdProvided_withdrawsBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.deleteBook(1L);

        verify(bookRepository).save(book);
        assertThat(book.isWithdrawn()).isTrue();
    }

    @Test
    void restoreBook_whenBookIsWithdrawnAndNewCopiesNumberProvided_restoresBookAndChangeTotalCopiesCorrectly() {
        RestoreBookRequestDTO dto = new RestoreBookRequestDTO(1);
        book.setWithdrawn(true);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.restoreBook(1L, dto);

        assertThat(book.isWithdrawn()).isFalse();
        assertThat(book.getTotalCopies()).isEqualTo(3);
        assertThat(book.getAvailableCopies()).isEqualTo(1);
        verify(bookRepository).save(book);
    }

    @Test
    void restoreBook_whenBookIsWithdrawnAndNoNewCopiesNumber_restoresBookWithOldCopies() {
        RestoreBookRequestDTO dto = new RestoreBookRequestDTO();
        book.setWithdrawn(true);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.restoreBook(1L, dto);

        assertThat(book.isWithdrawn()).isFalse();
        assertThat(book.getTotalCopies()).isEqualTo(5);
        assertThat(book.getAvailableCopies()).isEqualTo(3);
        verify(bookRepository).save(book);
    }

    @Test
    void restoreBook_whenBookIsNotWithdrawn_throwsException() {
        RestoreBookRequestDTO dto = new RestoreBookRequestDTO(1);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> bookService.restoreBook(1L, dto))
                .isInstanceOf(BookNotWithdrawnException.class);
        verify(bookRepository, never()).save(book);
    }
}
