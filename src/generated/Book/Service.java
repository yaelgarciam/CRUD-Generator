package com.ai.crud.service;

import com.ai.crud.entity.Book;
import com.ai.crud.repository.BookRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public Book create(Book book) {
        Objects.requireNonNull(book, "book must not be null");
        book.setId(null);
        return repository.save(book);
    }

    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Book findById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id " + id));
    }

    public Book update(Long id, Book book) {
        Objects.requireNonNull(book, "book must not be null");
        Book existing = findById(id);
        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        existing.setPublishedDate(book.getPublishedDate());
        existing.setIsbn(book.getIsbn());
        existing.setPrice(book.getPrice());
        return repository.save(existing);
    }

    public void delete(Long id) {
        Book existing = findById(id);
        repository.delete(existing);
    }
}
