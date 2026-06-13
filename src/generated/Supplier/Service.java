package com.ai.crud.service;

import com.ai.crud.entity.Supplier;
import com.ai.crud.repository.SupplierRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class SupplierService {

    private final SupplierRepository repository;

    public SupplierService(SupplierRepository repository) {
        this.repository = repository;
    }

    public Supplier create(Supplier supplier) {
        Objects.requireNonNull(supplier, "supplier must not be null");
        supplier.setId(null);
        return repository.save(supplier);
    }

    @Transactional(readOnly = true)
    public List<Supplier> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Supplier findById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found with id " + id));
    }

    public Supplier update(Long id, Supplier supplier) {
        Objects.requireNonNull(supplier, "supplier must not be null");
        Supplier existing = findById(id);
        existing.setName(supplier.getName());
        existing.setEmail(supplier.getEmail());
        existing.setPhone(supplier.getPhone());
        existing.setActiveStatus(supplier.getActiveStatus());
        return repository.save(existing);
    }

    public void delete(Long id) {
        Supplier existing = findById(id);
        repository.delete(existing);
    }
}
