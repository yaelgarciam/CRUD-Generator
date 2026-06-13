package com.ai.crud.service;

import com.ai.crud.entity.Supplier;
import com.ai.crud.repository.SupplierRepository;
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
class SupplierServiceTest {

    @Mock
    private SupplierRepository repository;

    @InjectMocks
    private SupplierService service;

    @Test
    void givenValidSupplier_whenCreate_thenSavesEntity() {
        Supplier supplier = new Supplier();
        Supplier saved = new Supplier();
        saved.setId(1L);
        when(repository.save(supplier)).thenReturn(saved);

        Supplier result = service.create(supplier);

        assertEquals(1L, result.getId());
        verify(repository).save(supplier);
    }

    @Test
    void givenNullSupplier_whenCreate_thenThrowsException() {
        assertThrows(NullPointerException.class, () -> service.create(null));
    }

    @Test
    void givenExistingId_whenFindById_thenReturnsEntity() {
        Supplier supplier = new Supplier();
        supplier.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(supplier));

        Supplier result = service.findById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void givenMissingId_whenFindById_thenThrowsEntityNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void givenRepositoryData_whenFindAll_thenReturnsAllEntities() {
        when(repository.findAll()).thenReturn(List.of(new Supplier(), new Supplier()));

        List<Supplier> result = service.findAll();

        assertEquals(2, result.size());
    }

    @Test
    void givenExistingId_whenDelete_thenDeletesEntity() {
        Supplier supplier = new Supplier();
        when(repository.findById(1L)).thenReturn(Optional.of(supplier));

        service.delete(1L);

        verify(repository).delete(supplier);
    }
}
