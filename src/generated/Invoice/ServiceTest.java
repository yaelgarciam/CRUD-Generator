package com.ai.crud.service;

import com.ai.crud.entity.Invoice;
import com.ai.crud.repository.InvoiceRepository;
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
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository repository;

    @InjectMocks
    private InvoiceService service;

    @Test
    void givenValidInvoice_whenCreate_thenSavesEntity() {
        Invoice invoice = new Invoice();
        Invoice saved = new Invoice();
        saved.setId(1L);
        when(repository.save(invoice)).thenReturn(saved);

        Invoice result = service.create(invoice);

        assertEquals(1L, result.getId());
        verify(repository).save(invoice);
    }

    @Test
    void givenNullInvoice_whenCreate_thenThrowsException() {
        assertThrows(NullPointerException.class, () -> service.create(null));
    }

    @Test
    void givenExistingId_whenFindById_thenReturnsEntity() {
        Invoice invoice = new Invoice();
        invoice.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(invoice));

        Invoice result = service.findById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void givenMissingId_whenFindById_thenThrowsEntityNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void givenRepositoryData_whenFindAll_thenReturnsAllEntities() {
        when(repository.findAll()).thenReturn(List.of(new Invoice(), new Invoice()));

        List<Invoice> result = service.findAll();

        assertEquals(2, result.size());
    }

    @Test
    void givenExistingId_whenDelete_thenDeletesEntity() {
        Invoice invoice = new Invoice();
        when(repository.findById(1L)).thenReturn(Optional.of(invoice));

        service.delete(1L);

        verify(repository).delete(invoice);
    }
}
