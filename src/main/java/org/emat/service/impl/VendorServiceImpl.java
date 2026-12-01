package org.emat.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.emat.dto.VendorDropdownDTO;
import org.emat.dto.VendorRequestDTO;
import org.emat.dto.VendorResponseDTO;
import org.emat.entity.User;
import org.emat.entity.Vendor;
import org.emat.enums.Role;
import org.emat.mapper.VendorMapper;
import org.emat.repository.UserRepository;
import org.emat.repository.VendorRepository;
import org.emat.service.VendorService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VendorServiceImpl implements VendorService {

    private static final String DEFAULT_MANPOWER_AGENCY_PASSWORD = "Password@123";

    private final VendorRepository vendorRepository;
    private final VendorMapper vendorMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /** Create Vendor */
    @Override
    @Transactional
    public VendorResponseDTO createVendor(VendorRequestDTO request) {

        Vendor vendor = new Vendor();

        vendorMapper.updateEntityFromRequest(request, vendor);

        vendor.setCreatedDate(LocalDateTime.now());

        Vendor savedVendor = vendorRepository.save(vendor);

        createManpowerAgencyUserIfAbsent(savedVendor);

        return vendorMapper.toResponse(savedVendor);
    }

    private void createManpowerAgencyUserIfAbsent(Vendor vendor) {
        String email = vendor.getEmail();
        if (email == null || email.isBlank()) {
            log.warn("Skipping MANPOWER_AGENCY user creation: vendor email is not provided");
            return;
        }
        if (userRepository.existsByUsername(email) || userRepository.existsByEmail(email)) {
            log.info("Skipping MANPOWER_AGENCY user creation: user already exists for {}", email);
            return;
        }

        User user = new User();
        user.setUsername(email);
        user.setPassword(passwordEncoder.encode(DEFAULT_MANPOWER_AGENCY_PASSWORD));
        user.setEmail(email);
        user.setFirstName(vendor.getVendorName());
        user.setContactNo(vendor.getContactNo());
        user.setDistrict(vendor.getDistrict());
        user.setState(vendor.getState());
        user.setRole(Role.MANPOWER_AGENCY);
        user.setActive(true);

        User savedUser = userRepository.save(user);
        vendor.setUser(savedUser);
        vendorRepository.save(vendor);
        log.info("Created MANPOWER_AGENCY user with username {}", email);
    }

    /** Update Vendor */
    @Override
    public VendorResponseDTO updateVendor(Long id, VendorRequestDTO request) {

        Vendor vendor =
                vendorRepository
                        .findById(id)
                        .orElseThrow(() -> new RuntimeException("Vendor not found"));

        vendorMapper.updateEntityFromRequest(request, vendor);

        vendor.setUpdatedDate(LocalDateTime.now());

        Vendor updatedVendor = vendorRepository.save(vendor);

        return vendorMapper.toResponse(updatedVendor);
    }

    /** Get Vendor By Id */
    @Override
    public VendorResponseDTO getVendorById(Long id) {

        Vendor vendor =
                vendorRepository
                        .findById(id)
                        .orElseThrow(() -> new RuntimeException("Vendor not found"));

        return vendorMapper.toResponse(vendor);
    }

    @Override
    public VendorResponseDTO getVendorByUserId(Long userId) {

        Vendor vendor =
                vendorRepository
                        .findByUserId(userId)
                        .orElseThrow(
                                () -> new RuntimeException("Vendor not found for user: " + userId));

        return vendorMapper.toResponse(vendor);
    }

    /** Get All Vendors */
    @Override
    public List<VendorResponseDTO> getAllVendors() {

        return vendorRepository.findAll().stream().map(vendorMapper::toResponse).toList();
    }

    /** Delete Vendor */
    @Override
    public void deleteVendor(Long id) {

        Vendor vendor =
                vendorRepository
                        .findById(id)
                        .orElseThrow(() -> new RuntimeException("Vendor not found"));

        vendorRepository.delete(vendor);
    }

    /** Vendor Dropdown */
    @Override
    public List<VendorDropdownDTO> getVendorDropdown() {

        return vendorRepository.findAll().stream()
                .filter(v -> Boolean.TRUE.equals(v.getActive()))
                .map(vendorMapper::toDropdown)
                .toList();
    }
}
