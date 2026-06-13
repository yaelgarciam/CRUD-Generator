package com.ai.crud.service;

import com.ai.crud.entity.Book;
import com.ai.crud.repository.BookRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository repository;

    @InjectMocks
    private BookService service;

    @Test
    void givenValidBook_whenCreate_thenSavesEntity() {
        Book book = new Book();
        Book saved = new Book();
        saved.setId(1L);
        when(repository.save(book)).thenReturn(saved);

        Book result = service.create(book);

        assertEquals(1L, result.getId());
        verify(repository).save(book);
    }

    @Test
    void givenNullBook_whenCreate_thenThrowsException() {
        assertThrows(NullPointerException.class, () -> service.create(null));
    }

    @Test
    void givenExistingId_whenFindById_thenReturnsEntity() {
        Book book = new Book();
        book.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(book));

        Book result = service.findById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void givenMissingId_whenFindById_thenThrowsEntityNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void givenRepositoryData_whenFindAll_thenReturnsAllEntities() {
        when(repository.findAll()).thenReturn(List.of(new Book(), new Book()));

        List<Book> result = service.findAll();

        assertEquals(2, result.size());
    }

    @Test
    void givenExistingId_whenDelete_thenDeletesEntity() {
        Book book = new Book();
        when(repository.findById(1L)).thenReturn(Optional.of(book));

        service.delete(1L);

        verify(repository).delete(book);
    }
}
