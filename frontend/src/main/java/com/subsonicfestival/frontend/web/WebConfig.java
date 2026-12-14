package com.subsonicfestival.frontend.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registro de los interceptores de sesion.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SesionInterceptor sesionInterceptor;

    /**
     * Crea una instancia de {@code WebConfig} con los valores especificados.
     *
     * @param sesionInterceptor Interceptor que aplica las reglas de sesi?n a las rutas web.
     */
    public WebConfig(SesionInterceptor sesionInterceptor) {
        this.sesionInterceptor = sesionInterceptor;
    }

    /**
     * Registra los interceptores web de la aplicación.
     *
     * @param registry Registro de Spring al que se a?ade el interceptor.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sesionInterceptor)
                .addPathPatterns("/perfil", "/perfil/**", "/admin", "/admin/**",
                        "/proveedor", "/proveedor/**");
    }
}
