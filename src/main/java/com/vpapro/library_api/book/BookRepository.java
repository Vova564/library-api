package com.vpapro.library_api.book;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<BookEntity, Long> {

    List<BookEntity> findAllByWithdrawnIsFalse();

    Optional<BookEntity> findByIsbn(String isbn);
}
