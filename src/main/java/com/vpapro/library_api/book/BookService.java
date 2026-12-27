package com.vpapro.library_api.book;

import com.vpapro.library_api.book.dto.requests.CreateBookRequestDTO;
import com.vpapro.library_api.book.dto.requests.RestoreBookRequestDTO;
import com.vpapro.library_api.book.dto.requests.UpdateBookRequestDTO;
import com.vpapro.library_api.exceptions.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper mapper;

    public List<BookEntity> findAllBooks() {
        return bookRepository.findAll();
    }

    public List<BookEntity> findAllActiveBooks() {
        return bookRepository.findAllByWithdrawnIsFalse();
    }

    public BookEntity findBook(final Long id) {
        return bookRepository.findById(id)
                .orElseThrow(BookNotFoundException::new);
    }

    public BookEntity findActiveBook(final Long id) {
        BookEntity bookEntity = findBook(id);

        if (bookEntity.isWithdrawn()) {
            throw new BookNotFoundException();
        }

        return bookEntity;
    }

    public BookEntity addBook(final CreateBookRequestDTO createBookRequestDTO) {
        if (bookRepository.existsByIsbn(createBookRequestDTO.isbn())){
            throw new BookAlreadyExistException();
        }

        return bookRepository.save(mapper.mapFromCreateBookRequestDTOToBookEntity(createBookRequestDTO));
    }

    public BookEntity updateBook(final Long id, final UpdateBookRequestDTO updateBookRequestDTO) {
        BookEntity bookFromDatabase = findBook(id);

        if (updateBookRequestDTO.title() != null) {
            bookFromDatabase.setTitle(updateBookRequestDTO.title());
        }

        if (updateBookRequestDTO.author() != null) {
            bookFromDatabase.setAuthor(updateBookRequestDTO.author());
        }

        if (updateBookRequestDTO.totalCopies() != null) {
            int borrowedBooks = bookFromDatabase.getTotalCopies() - bookFromDatabase.getAvailableCopies();
            int minAllowedCopies = Math.max(1, borrowedBooks);
            if (updateBookRequestDTO.totalCopies() < minAllowedCopies) {
                throw new InvalidTotalCopiesException(minAllowedCopies);
            }
            bookFromDatabase.setAvailableCopies(updateBookRequestDTO.totalCopies() - borrowedBooks);
            bookFromDatabase.setTotalCopies(updateBookRequestDTO.totalCopies());
        }

        return bookRepository.save(bookFromDatabase);
    }

    public void deleteBook(final Long id) {
        BookEntity book = findBook(id);
        book.setWithdrawn(true);
        bookRepository.save(book);
    }

    public BookEntity restoreBook(Long id, RestoreBookRequestDTO restoreBookRequestDTO) {
        BookEntity bookFromDatabase = findBook(id);

        if (!bookFromDatabase.isWithdrawn()) {
            throw new BookNotWithdrawnException();
        }

        bookFromDatabase.setWithdrawn(false);
        if (restoreBookRequestDTO.copiesOnShelf() != null) {
            int borrowedBooks = bookFromDatabase.getTotalCopies() - bookFromDatabase.getAvailableCopies();
            bookFromDatabase.setTotalCopies(restoreBookRequestDTO.copiesOnShelf() + borrowedBooks);
            bookFromDatabase.setAvailableCopies(restoreBookRequestDTO.copiesOnShelf());
        }

        return bookRepository.save(bookFromDatabase);
    }
}
