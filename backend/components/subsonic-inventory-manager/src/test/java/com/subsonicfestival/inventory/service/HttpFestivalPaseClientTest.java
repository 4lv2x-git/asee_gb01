package com.subsonicfestival.inventory.service;

import com.sun.net.httpserver.HttpServer;
import com.subsonicfestival.inventory.exception.InsufficientStockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Pruebas del cliente HTTP que consulta y actualiza la disponibilidad de pases.
 */
class HttpFestivalPaseClientTest {

    private MockRestServiceServer server;
    private HttpFestivalPaseClient client;

    /**
     * Inicializa el servidor simulado y el cliente que se utilizarán en las pruebas.
     */
    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        client = new HttpFestivalPaseClient(restTemplate, "http://festivals/");
    }

    /**
     * Gestiona la operación de pase y reduce su festival stock.
     */
    @Test
    void loadsPassAndDecrementsItsFestivalStock() {
        server.expect(requestTo("http://festivals/eventos/1/pases/2/disponibilidad?cantidad=2"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"existeEvento\":true,\"existePase\":true,\"disponible\":true}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://festivals/eventos/1/pases/2"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"id\":\"2\",\"eventoId\":\"1\",\"nombre\":\"Pase VIP\",\"precio\":149.0}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://festivals/eventos/1/pases/2/stock"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(jsonPath("$.operacion").value("decrementar"))
                .andExpect(jsonPath("$.cantidad").value(2))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        FestivalPaseClient.Pase pase = client.obtenerPaseDisponible("1", "2", 2);
        client.ajustarStock("1", "2", "decrementar", 2);

        assertEquals("Pase VIP", pase.nombre());
        assertEquals(149.0, pase.precio());
        server.verify();
    }

    /**
     * Gestiona la operación de no disponible pase before loading su detalles.
     */
    @Test
    void rejectsUnavailablePassBeforeLoadingItsDetails() {
        server.expect(requestTo("http://festivals/eventos/1/pases/2/disponibilidad?cantidad=3"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"existeEvento\":true,\"existePase\":true,\"disponible\":false}",
                        MediaType.APPLICATION_JSON));

        assertThrows(
                InsufficientStockException.class,
                () -> client.obtenerPaseDisponible("1", "2", 3));
        server.verify();
    }

    @Test
    void loadsPassDetailsWithoutRequiringAvailableStock() {
        server.expect(requestTo("http://festivals/eventos/1/pases/2"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"id\":\"2\",\"eventoId\":\"1\",\"nombre\":\"Pase agotado\",\"precio\":149.0}",
                        MediaType.APPLICATION_JSON));

        FestivalPaseClient.Pase pase = client.obtenerPase("1", "2");

        assertEquals("Pase agotado", pase.nombre());
        assertEquals(149.0, pase.precio());
        server.verify();
    }

    /**
     * producción la operación de cliente puede enviar PATCH solicitudes.
     *
     * @throws IOException si la operación no puede completarse correctamente.
     */
    @Test
    void productionClientCanSendPatchRequests() throws IOException {
        HttpServer festivalServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicReference<String> requestMethod = new AtomicReference<>();
        AtomicReference<String> requestBody = new AtomicReference<>();
        festivalServer.createContext("/eventos/1/pases/2/stock", exchange -> {
            requestMethod.set(exchange.getRequestMethod());
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] response = "{}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            try (var responseBody = exchange.getResponseBody()) {
                responseBody.write(response);
            }
        });
        festivalServer.start();

        try {
            HttpFestivalPaseClient productionClient = new HttpFestivalPaseClient(
                    new RestTemplateBuilder(),
                    "http://127.0.0.1:" + festivalServer.getAddress().getPort());

            productionClient.ajustarStock("1", "2", "decrementar", 1);

            assertEquals("PATCH", requestMethod.get());
            assertEquals("{\"operacion\":\"decrementar\",\"cantidad\":1}", requestBody.get());
        } finally {
            festivalServer.stop(0);
        }
    }
}
