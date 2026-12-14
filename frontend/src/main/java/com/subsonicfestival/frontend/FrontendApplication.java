package com.subsonicfestival.frontend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * Aplicación Spring Boot que sirve la web de Subsonic Festival.
 *
 * <p>Incluye la página principal, el acceso y perfil de usuario, el panel de
 * administración y un proxy same-origin hacia el microservicio
 * {@code subsonic-users-auth}.</p>
 */
@SpringBootApplication
public class FrontendApplication {

    /**
     * Inicia la aplicación con los argumentos recibidos.
     *
     * @param args argumentos recibidos al iniciar la aplicación.
     */
    public static void main(String[] args) {
        SpringApplication.run(FrontendApplication.class, args);
    }

    /**
     * Crea el cliente HTTP utilizado para las llamadas al servicio.
     *
     * @return resultado de la operación de frontend.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
