package org.emat.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import org.emat.config.CorsConfig;
import org.emat.config.EncryptedIdConverter;
import org.emat.config.EncryptedIdResolver;
import org.emat.config.EncryptedIdResolverOrderingPostProcessor;
import org.emat.config.JwtAuthenticationFilter;
import org.emat.config.SecurityConfig;
import org.emat.config.WebConfig;
import org.emat.dto.LoginRequest;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import org.emat.dto.serializer.PiiStringEncryptSerializer;
import org.emat.entity.User;
import org.emat.enums.Role;
import org.emat.exception.GlobalExceptionHandler;
import org.emat.repository.UserRepository;
import org.emat.repository.VendorRepository;
import org.emat.service.CaptchaService;
import org.emat.service.ChangePasswordService;
import org.emat.service.EndpointRolePolicyService;
import org.emat.service.JwtService;
import org.emat.service.UserService;
import org.emat.service.impl.JwtServiceImpl;
import org.emat.service.impl.UserServiceImpl;
import org.emat.util.PiiEncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/** Enabling / disabling users, run against the real security configuration (no database). */
@SpringJUnitWebConfig(UserStatusSecurityTest.TestConfig.class)
@TestPropertySource(
        properties = {
            "jwt.secret=test-secret-test-secret-test-secret-1234",
            "pii.encryption.secret-key=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE="
        })
class UserStatusSecurityTest {

    /** Any endpoint that only needs a logged-in user. */
    private static final String PROTECTED = "/users/by-role?role=BSE";

    @Autowired private WebApplicationContext context;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;
    @Autowired private PiiEncryptionService encryptionService;
    @Autowired private UserController userController;

    private MockMvc mvc;
    private User admin;
    private User bse;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        reset(userRepository);
        when(userRepository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        admin = addUser(1L, "admin", Role.ADMINISTRATOR);
        bse = addUser(2L, "bse", Role.BSE);
    }

    @Test
    void disablingRejectsExistingTokenAndEnablingAllowsAccessAgain() throws Exception {
        callWithToken(bse).andExpect(status().isOk());

        setStatus(admin, 2, "{\"active\":false}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));
        callWithToken(bse).andExpect(status().isForbidden());

        setStatus(admin, 2, "{\"active\":true}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(true));
        callWithToken(bse).andExpect(status().isOk());
    }

    @Test
    void disablingEndsExistingHttpSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        login(session);
        mvc.perform(get(PROTECTED).session(session)).andExpect(status().isOk());

        bse.setActive(false);

        mvc.perform(get(PROTECTED).session(session)).andExpect(status().isForbidden());
        assertTrue(session.isInvalid());
    }

    @Test
    void disabledUserCannotLogIn() {
        bse.setActive(false);
        assertThrows(
                DisabledException.class,
                () -> login(new MockHttpSession()));
    }

    @Test
    void staleTokenOfDisabledUserDoesNotBlockPublicEndpoints() throws Exception {
        bse.setActive(false);
        mvc.perform(post("/users/logout").header("Authorization", bearer(bse)))
                .andExpect(status().isOk());
    }

    @Test
    void onlyAdministratorsMayChangeStatus() throws Exception {
        for (Role role : Role.values()) {
            if (role != Role.ADMINISTRATOR) {
                bse.setRole(role);
                setStatus(bse, 1, "{\"active\":false}").andExpect(status().isForbidden());
            }
        }
        mvc.perform(
                        patch("/users/1/status")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"active\":false}"))
                .andExpect(status().isForbidden());
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsInvalidChanges() throws Exception {
        setStatus(admin, 1, "{\"active\":false}").andExpect(status().isBadRequest());
        setStatus(admin, 2, "{}").andExpect(status().isBadRequest());
        setStatus(admin, 99, "{\"active\":false}").andExpect(status().isNotFound());
        verify(userRepository, never()).saveAndFlush(any());
    }

    private User addUser(Long id, String username, Role role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("pw"));
        user.setRole(role);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        return user;
    }

    /** Calls the controller directly, as the JSON password field must be RSA-encrypted. */
    private void login(MockHttpSession session) {
        LoginRequest request = new LoginRequest();
        request.setUsername("bse");
        request.setPassword("pw");
        var httpRequest = new MockHttpServletRequest();
        httpRequest.setSession(session);
        try {
            userController.login(request, httpRequest, new MockHttpServletResponse());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private String bearer(User user) {
        return "Bearer " + jwtService.generateToken(user.getUsername());
    }

    private ResultActions callWithToken(User user) throws Exception {
        return mvc.perform(get(PROTECTED).header("Authorization", bearer(user)));
    }

    private ResultActions setStatus(User caller, long id, String body) throws Exception {
        return mvc.perform(
                patch("/users/" + encryptionService.encryptId(id) + "/status")
                        .header("Authorization", bearer(caller))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body));
    }

    @Configuration
    @EnableWebMvc
    @Import({
        SecurityConfig.class,
        CorsConfig.class,
        JwtAuthenticationFilter.class,
        WebConfig.class,
        EncryptedIdConverter.class,
        EncryptedIdResolver.class,
        EncryptedIdResolverOrderingPostProcessor.class,
        PiiEncryptionService.class,
        PiiIdEncryptSerializer.class,
        PiiStringEncryptSerializer.class,
        JwtServiceImpl.class,
        UserController.class,
        GlobalExceptionHandler.class
    })
    static class TestConfig {

        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        EndpointRolePolicyService endpointRolePolicyService() {
            EndpointRolePolicyService service = mock(EndpointRolePolicyService.class);
            when(service.resolveRoles(anyString())).thenThrow(new IllegalArgumentException());
            return service;
        }

        @Bean
        UserService userService(
                UserRepository users, PasswordEncoder encoder, ApplicationEventPublisher events) {
            return new UserServiceImpl(users, encoder, mock(VendorRepository.class), events);
        }

        @Bean
        CaptchaService captchaService() {
            return mock(CaptchaService.class);
        }

        @Bean
        ChangePasswordService changePasswordService() {
            return mock(ChangePasswordService.class);
        }
    }
}
