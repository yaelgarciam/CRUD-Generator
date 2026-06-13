package com.ai.crud.service;

import com.ai.crud.entity.Invoice;
import com.ai.crud.repository.InvoiceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository repository;

    public InvoiceService(InvoiceRepository repository) {
        this.repository = repository;
    }

    public Invoice create(Invoice invoice) {
        Objects.requireNonNull(invoice, "invoice must not be null");
        invoice.setId(null);
        return repository.save(invoice);
    }

    @Transactional(readOnly = true)
    public List<Invoice> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Invoice findById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found with id " + id));
    }

    public Invoice update(Long id, Invoice invoice) {
        Objects.requireNonNull(invoice, "invoice must not be null");
        Invoice existing = findById(id);
        existing.setNumber(invoice.getNumber());
        existing.setTotalAmount(invoice.getTotalAmount());
        existing.setDueDate(invoice.getDueDate());
        existing.setStatus(invoice.getStatus());
        return repository.save(existing);
    }

    public void delete(Long id) {
        Invoice existing = findById(id);
        repository.delete(existing);
    }
}
