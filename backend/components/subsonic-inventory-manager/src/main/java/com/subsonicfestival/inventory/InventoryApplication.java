package com.subsonicfestival.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación inventory.
 */
@SpringBootApplication
public class InventoryApplication {

    /**
     * Inicia la aplicación con los argumentos recibidos.
     *
     * @param args argumentos recibidos al iniciar la aplicación.
     */
    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }
}
