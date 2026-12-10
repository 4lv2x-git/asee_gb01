package com.subsonicfestival.frontend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.subsonicfestival.frontend.web.Sesion;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class GatewayControllerTest {

    @Test
    void proxyDoesNotForwardHopByHopOrBodyFramingHeaders() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        GatewayController controller = new GatewayController(
                restTemplate,
                org.mockito.Mockito.mock(Sesion.class),
                "http://events.test",
                "http://artists.test",
                "http://auth.test",
                "http://inventory.test",
                "http://grounds.test");

        server.expect(requestTo("http://inventory.test/inventario/productos?tipo=merchandising"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.TRANSFER_ENCODING, "chunked")
                        .header(HttpHeaders.CONNECTION, "keep-alive, X-Connection-Option")
                        .header(HttpHeaders.CONTENT_LENGTH, "2")
                        .header(HttpHeaders.CONTENT_ENCODING, "gzip")
                        .header("X-Connection-Option", "close")
                        .header("X-Upstream-Trace", "trace-id"));

        var response = controller.products(java.util.Map.of("tipo", "merchandising"));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getHeaders()).doesNotContainKeys(
                HttpHeaders.TRANSFER_ENCODING,
                HttpHeaders.CONNECTION,
                HttpHeaders.CONTENT_LENGTH,
                HttpHeaders.CONTENT_ENCODING,
                "X-Connection-Option");
        assertThat(response.getHeaders().getFirst("X-Upstream-Trace")).isEqualTo("trace-id");
        server.verify();
    }
}
