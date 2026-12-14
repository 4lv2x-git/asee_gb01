package com.subsonicfestival.inventory.config;

import com.subsonicfestival.inventory.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertThrows;

class UserContextHelperTest {

    @Test
    void doesNotInventAUserWhenAuthorizationIsMissing() {
        UserContextHelper helper = new UserContextHelper(
                new RestTemplateBuilder(),
                "http://auth");
        HttpServletRequest request = new MockHttpServletRequest();

        assertThrows(UnauthorizedException.class, () -> helper.obtenerUsuarioAutenticado(request));
    }
}
