package com.ai.crud.service;

import com.ai.crud.entity.Product;
import com.ai.crud.repository.ProductRepository;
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
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void givenValidProduct_whenCreate_thenSavesEntity() {
        Product product = new Product();
        Product saved = new Product();
        saved.setId(1L);
        when(repository.save(product)).thenReturn(saved);

        Product result = service.create(product);

        assertEquals(1L, result.getId());
        verify(repository).save(product);
    }

    @Test
    void givenNullProduct_whenCreate_thenThrowsException() {
        assertThrows(NullPointerException.class, () -> service.create(null));
    }

    @Test
    void givenExistingId_whenFindById_thenReturnsEntity() {
        Product product = new Product();
        product.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        Product result = service.findById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void givenMissingId_whenFindById_thenThrowsEntityNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void givenRepositoryData_whenFindAll_thenReturnsAllEntities() {
        when(repository.findAll()).thenReturn(List.of(new Product(), new Product()));

        List<Product> result = service.findAll();

        assertEquals(2, result.size());
    }

    @Test
    void givenExistingId_whenDelete_thenDeletesEntity() {
        Product product = new Product();
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        service.delete(1L);

        verify(repository).delete(product);
    }
}
