package org.emat.service.impl;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.emat.dto.CreateUserRequest;
import org.emat.dto.UserResponse;
import org.emat.entity.User;
import org.emat.entity.Vendor;
import org.emat.enums.Role;
import org.emat.event.UserCreatedEvent;
import org.emat.exception.EntityNotFoundException;
import org.emat.repository.UserRepository;
import org.emat.repository.VendorRepository;
import org.emat.service.UserService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service class for User operations. */
@Service
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final VendorRepository vendorRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            VendorRepository vendorRepository,
            ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.vendorRepository = vendorRepository;
        this.eventPublisher = eventPublisher;
    }

    /** Create a new user. */
    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setDistrict(request.getDistrict());
        user.setState(request.getState());
        user.setRole(request.getRole());
        user.setContactNo(request.getContactNo());
        user.setActive(true);

        User savedUser = userRepository.save(user);

        if (Role.MANPOWER_AGENCY.equals(request.getRole())) {

            Vendor vendor = new Vendor();
            vendor.setVendorName(request.getFirstName() + " " + request.getLastName());
            vendor.setEmail(request.getEmail());
            vendor.setUser(savedUser);
            vendor.setDistrict(request.getDistrict());
            vendor.setState(request.getState());
            vendor.setContactNo(request.getContactNo());
            vendorRepository.save(vendor);
        }

        // Welcome email goes out only after this transaction commits (see WelcomeEmailListener).
        eventPublisher.publishEvent(
                new UserCreatedEvent(
                        savedUser.getId(),
                        savedUser.getUsername(),
                        savedUser.getEmail(),
                        savedUser.getFirstName(),
                        savedUser.getLastName()));

        return convertToResponse(savedUser);
    }

    /** Enable or disable a user. */
    @Override
    public UserResponse updateUserStatus(Long id, Boolean active, String currentUsername) {
        if (active == null) {
            throw new IllegalArgumentException("active is required");
        }
        User user =
                userRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new EntityNotFoundException("User not found with id: " + id));
        // Also guarantees that at least one administrator always stays enabled.
        if (!active && user.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("You cannot disable your own account");
        }

        user.setActive(active);
        // Flush so that the response carries the new updatedAt.
        User savedUser = userRepository.saveAndFlush(user);
        log.info("User id {} {} by {}", id, active ? "enabled" : "disabled", currentUsername);
        return convertToResponse(savedUser);
    }

    /** Get a user by ID. */
    @Override
    public UserResponse getUserById(Long id) {
        User user =
                userRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "User not found with id: " + id));
        return convertToResponse(user);
    }

    /** Get a user by username. */
    @Override
    public UserResponse getUserByUsername(String username) {
        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "User not found with username: " + username));
        return convertToResponse(user);
    }

    /** Get all users. */
    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::convertToResponse).toList();
    }

    /** Get users by district. */
    @Override
    public List<UserResponse> getUsersByDistrict(String district) {
        return userRepository.findByDistrict(district).stream()
                .map(this::convertToResponse)
                .toList();
    }

    /** Get users by state. */
    @Override
    public List<UserResponse> getUsersByState(String state) {
        return userRepository.findByState(state).stream().map(this::convertToResponse).toList();
    }

    /** Get users by district and state. */
    @Override
    public List<UserResponse> getUsersByDistrictAndState(String district, String state) {
        return userRepository.findByDistrictAndState(district, state).stream()
                .map(this::convertToResponse)
                .toList();
    }

    /** Get users by role. */
    @Override
    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findByRole(role).stream().map(this::convertToResponse).toList();
    }

    /** Get users by district and role. */
    @Override
    public List<UserResponse> getUsersByDistrictAndRole(String district, Role role) {
        return userRepository.findByDistrictAndRole(district, role).stream()
                .map(this::convertToResponse)
                .toList();
    }

    /** Get users by state and role. */
    @Override
    public List<UserResponse> getUsersByStateAndRole(String state, Role role) {
        return userRepository.findByStateAndRole(state, role).stream()
                .map(this::convertToResponse)
                .toList();
    }

    /** Get users by district, state, and role. */
    @Override
    public List<UserResponse> getUsersByDistrictAndStateAndRole(
            String district, String state, Role role) {
        return userRepository.findByDistrictAndStateAndRole(district, state, role).stream()
                .map(this::convertToResponse)
                .toList();
    }

    /** Convert User entity to UserResponse DTO. */
    private UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getDistrict(),
                user.getState(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getContactNo());
    }
}
