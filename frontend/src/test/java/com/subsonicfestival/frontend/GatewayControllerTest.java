package com.subsonicfestival.frontend;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestTemplate;

/**
 * Tests del gateway tras corregir la vulnerabilidad S7044 (API traversal):
 * los ids de path se validan con requireSafeId y solo se reenvian peticiones
 * a las URLs base configuradas de los microservicios.
 */
class GatewayControllerTest {

    private static final String EVENTS = "http://events";
    private static final String ARTISTS = "http://artists";
    private static final String AUTH = "http://auth";
    private static final String INVENTORY = "http://inventory";
    private static final String GROUNDS = "http://grounds";

    private RestTemplate restTemplate;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        ResponseEntity<Object> ok = ResponseEntity.ok().build();
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(HttpEntity.class), eq(Object.class)))
                .thenReturn(ok);
        GatewayController controller = new GatewayController(restTemplate, EVENTS, ARTISTS, AUTH, INVENTORY, GROUNDS);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getEventConIdValido() throws Exception {
        mockMvc.perform(get("/api/gateway/events/{id}", "1")).andExpect(status().isOk());
        verify(restTemplate).exchange(eq(EVENTS + "/eventos/1"), eq(HttpMethod.GET), any(), eq(Object.class));
    }

    @Test
    void getEventPassesConIdValido() throws Exception {
        mockMvc.perform(get("/api/gateway/events/{id}/passes", "1")).andExpect(status().isOk());
        verify(restTemplate).exchange(eq(EVENTS + "/eventos/1/pases"), eq(HttpMethod.GET), any(), eq(Object.class));
    }

    @Test
    void getEventScheduleConIdValido() throws Exception {
        mockMvc.perform(get("/api/gateway/events/{id}/schedule", "1")).andExpect(status().isOk());
        verify(restTemplate).exchange(eq(EVENTS + "/eventos/1/escaleta"), eq(HttpMethod.GET), any(), eq(Object.class));
    }

    @Test
    void getArtistConIdValido() throws Exception {
        mockMvc.perform(get("/api/gateway/artists/{id}", "abc-1")).andExpect(status().isOk());
        verify(restTemplate).exchange(eq(ARTISTS + "/v1/artistas/abc-1"), eq(HttpMethod.GET), any(), eq(Object.class));
    }

    @Test
    void getProductConIdValido() throws Exception {
        mockMvc.perform(get("/api/gateway/products/{id}", "7")).andExpect(status().isOk());
        verify(restTemplate).exchange(eq(INVENTORY + "/inventario/productos/7"), eq(HttpMethod.GET), any(), eq(Object.class));
    }

    @Test
    void putGroundConIdValido() throws Exception {
        mockMvc.perform(put("/api/gateway/grounds/{id}", "3")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        verify(restTemplate).exchange(eq(GROUNDS + "/api/grounds/3"), eq(HttpMethod.PUT), any(), eq(Object.class));
    }

    @Test
    void deleteGroundConIdValido() throws Exception {
        mockMvc.perform(delete("/api/gateway/grounds/{id}", "3")).andExpect(status().isOk());
        verify(restTemplate).exchange(eq(GROUNDS + "/api/grounds/3"), eq(HttpMethod.DELETE), any(), eq(Object.class));
    }

    @Test
    void rentGroundConIdValido() throws Exception {
        mockMvc.perform(post("/api/gateway/grounds/{id}/rent", "3")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        verify(restTemplate).exchange(eq(GROUNDS + "/api/grounds/3/alquilar"), eq(HttpMethod.POST), any(), eq(Object.class));
    }

    @Test
    void getOrderConIdValido() throws Exception {
        mockMvc.perform(get("/api/gateway/orders/{id}", "9")).andExpect(status().isOk());
        verify(restTemplate).exchange(eq(INVENTORY + "/pedidos/9"), eq(HttpMethod.GET), any(), eq(Object.class));
    }

    @Test
    void cancelOrderConIdValido() throws Exception {
        mockMvc.perform(post("/api/gateway/orders/{id}/cancel", "9")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        verify(restTemplate).exchange(eq(INVENTORY + "/pedidos/9/cancelacion"), eq(HttpMethod.POST), any(), eq(Object.class));
    }

    @Test
    void getEntryConIdValido() throws Exception {
        mockMvc.perform(get("/api/gateway/entries/{id}", "4")).andExpect(status().isOk());
        verify(restTemplate).exchange(eq(INVENTORY + "/entradas/4"), eq(HttpMethod.GET), any(), eq(Object.class));
    }

    @Test
    void cancelEntryConIdValido() throws Exception {
        mockMvc.perform(post("/api/gateway/entries/{id}/cancel", "4")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        verify(restTemplate).exchange(eq(INVENTORY + "/entradas/4/cancelacion"), eq(HttpMethod.POST), any(), eq(Object.class));
    }

    @Test
    void idConBarraCodificadaDevuelve400() throws Exception {
        // "..%2Fadmin" se decodifica como path variable a "../admin": debe rechazarse
        mockMvc.perform(get("/api/gateway/products/{id}", "..%2Fadmin")).andExpect(status().isBadRequest());
    }

    @Test
    void idConEspaciosDevuelve400() throws Exception {
        mockMvc.perform(get("/api/gateway/events/{id}", "a b")).andExpect(status().isBadRequest());
    }
}
