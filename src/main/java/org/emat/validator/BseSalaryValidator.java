package org.emat.validator;

import lombok.RequiredArgsConstructor;
import org.emat.entity.BseSalary;
import org.emat.entity.Vendor;
import org.emat.exception.EntityNotFoundException;
import org.emat.repository.BseSalaryRepository;
import org.emat.repository.VendorRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BseSalaryValidator {

    private static final String BSE_SALARY_NOT_FOUND_MESSAGE = "BseSalary not found with id: ";
    private static final String VENDOR_NOT_FOUND_MESSAGE = "Vendor not found with id: ";

    private final BseSalaryRepository bseSalaryRepository;
    private final VendorRepository vendorRepository;

    public BseSalary getByIdOrThrow(Long id) {
        return bseSalaryRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(BSE_SALARY_NOT_FOUND_MESSAGE + id));
    }

    public Vendor getVendorOrThrow(Long id) {
        return vendorRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(VENDOR_NOT_FOUND_MESSAGE + id));
    }
}
