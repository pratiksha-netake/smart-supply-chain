package com.smartsupply.service;

import com.smartsupply.entity.Product;
import com.smartsupply.entity.Supplier;
import com.smartsupply.repository.ProductRepository;
import com.smartsupply.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final AuditService auditService;

    public SupplierService(SupplierRepository supplierRepository, ProductRepository productRepository, AuditService auditService) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.auditService = auditService;
    }

    public List<Map<String, Object>> listAll() {
        return supplierRepository.findAllByOrderByNameAsc().stream().map(s -> {
            List<String> suppliedNames = productRepository.findBySupplierId(s.getId())
                .stream().map(Product::getName).toList();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("supplierCode", s.getSupplierCode());
            m.put("name", s.getName());
            m.put("contactPerson", s.getContactPerson());
            m.put("contactEmail", s.getContactEmail());
            m.put("phone", s.getPhone());
            m.put("address", s.getAddress());
            m.put("leadTimeDays", s.getLeadTimeDays());
            m.put("avgActualLeadTimeDays", s.getAvgActualLeadTimeDays());
            m.put("reliabilityScore", s.getReliabilityScore());
            m.put("active", s.isActive());
            m.put("suppliedProducts", suppliedNames);
            m.put("suppliedCount", suppliedNames.size());
            return m;
        }).toList();
    }

    @Transactional
    public Supplier create(Supplier s) {
        if (s.getSupplierCode() == null || s.getSupplierCode().isBlank()) {
            s.setSupplierCode("SUP-" + (100 + supplierRepository.count() + 1));
        }
        if (s.getAvgActualLeadTimeDays() == null) {
            s.setAvgActualLeadTimeDays(s.getLeadTimeDays() != null ? s.getLeadTimeDays().doubleValue() : 7.0);
        }
        Supplier saved = supplierRepository.save(s);
        auditService.log("SUPPLIER_CREATED", "SUPPLIER", String.valueOf(saved.getId()), "Added supplier " + saved.getName());
        return saved;
    }

    @Transactional
    public Supplier update(Long id, Supplier payload) {
        Supplier existing = supplierRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Supplier not found: " + id));
        existing.setName(payload.getName());
        existing.setContactPerson(payload.getContactPerson());
        existing.setContactEmail(payload.getContactEmail());
        existing.setPhone(payload.getPhone());
        existing.setAddress(payload.getAddress());
        if (payload.getLeadTimeDays() != null) existing.setLeadTimeDays(payload.getLeadTimeDays());
        existing.setActive(payload.isActive());
        Supplier saved = supplierRepository.save(existing);
        auditService.log("SUPPLIER_UPDATED", "SUPPLIER", String.valueOf(saved.getId()), "Updated supplier " + saved.getName());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Supplier existing = supplierRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Supplier not found: " + id));
        if (!productRepository.findBySupplierId(id).isEmpty()) {
            existing.setActive(false);
            supplierRepository.save(existing);
            auditService.log("SUPPLIER_ARCHIVED", "SUPPLIER", String.valueOf(id), "Archived supplier with linked products");
        } else {
            supplierRepository.delete(existing);
            auditService.log("SUPPLIER_DELETED", "SUPPLIER", String.valueOf(id), "Deleted supplier " + existing.getName());
        }
    }
}
