package org.emat.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

class GlobalExceptionHandlerTest {

    @Test
    void duplicateBseEmailReturnsReadableConflict() {
        var cause =
                new SQLException(
                        "ORA-00001: unique constraint (EMAT.UX_IA_BSE_REC_ACTIVE_EMAIL) violated");

        var response =
                new GlobalExceptionHandler()
                        .handleDataIntegrityViolationException(
                                new DataIntegrityViolationException("could not execute", cause),
                                new ServletWebRequest(new MockHttpServletRequest()));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Email ID already exists", response.getBody().getDetail());
    }
}
