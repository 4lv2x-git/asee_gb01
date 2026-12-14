package com.subsonicfestival.inventory.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class HttpUsersAuthClientTest {

    private MockRestServiceServer server;
    private HttpUsersAuthClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        client = new HttpUsersAuthClient(restTemplate, "http://auth/", "internal-test-key");
    }

    @Test
    void requestsClientRoleFromUsersServiceWithInternalKey() {
        server.expect(requestTo(
                        "http://auth/v1/usuarios/usr-001/verificar-rol?rolEsperado=cliente"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Internal-Key", "internal-test-key"))
                .andRespond(withSuccess(
                        "{\"id\":\"usr-001\",\"rolValido\":true}",
                        MediaType.APPLICATION_JSON));

        assertTrue(client.esCliente("usr-001"));
        server.verify();
    }

    @Test
    void returnsFalseWhenUsersServiceReportsAnotherRole() {
        server.expect(requestTo(
                        "http://auth/v1/usuarios/usr-002/verificar-rol?rolEsperado=cliente"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Internal-Key", "internal-test-key"))
                .andRespond(withSuccess(
                        "{\"id\":\"usr-002\",\"rolValido\":false}",
                        MediaType.APPLICATION_JSON));

        assertFalse(client.esCliente("usr-002"));
        server.verify();
    }
}
