package com.example.ERP_MANAGEMENT_SYSTEM.service;

import com.example.ERP_MANAGEMENT_SYSTEM.entity.Supplier;
import com.example.ERP_MANAGEMENT_SYSTEM.exception.ResourceNotFoundException;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.SupplierRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierService {
    private final SupplierRepository repository;

    public SupplierService(SupplierRepository repository) {
        this.repository = repository;
    }

    public List<Supplier> findAll() { return repository.findAll(); }
    public Supplier find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
    }
    public Supplier save(Supplier supplier) { return repository.save(supplier); }
    public Supplier update(Long id, Supplier input) {
        Supplier supplier = find(id);
        supplier.setSupplierName(input.getSupplierName());
        supplier.setContactPerson(input.getContactPerson());
        supplier.setPhone(input.getPhone());
        supplier.setEmail(input.getEmail());
        supplier.setAddress(input.getAddress());
        return repository.save(supplier);
    }
    public void delete(Long id) { repository.delete(find(id)); }
    public long count() { return repository.count(); }
}
