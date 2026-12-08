package com.subsonicfestival.inventory.exception;

import com.subsonicfestival.inventory.dto.ErrorDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Componente de la aplicación responsable de global excepción handler.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Convierte la excepción de la aplicación en una respuesta HTTP.
     *
     * @param ex Excepci?n capturada cuyo estado y mensaje se convierten en respuesta.
     *
     * @return Respuesta con el c?digo, mensaje y estado HTTP definidos por la excepci?n de dominio.
     */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorDTO> handleAppException(AppException ex) {
        ErrorDTO error = ErrorDTO.builder()
                .codigo(ex.getCodigo())
                .mensaje(ex.getMessage())
                .build();
        return new ResponseEntity<>(error, ex.getStatus());
    }

    /**
     * Traduce los errores de validación a una respuesta HTTP.
     *
     * @param ex Excepci?n capturada cuyo estado y mensaje se convierten en respuesta.
     *
     * @return Respuesta 400 con los mensajes de validaci?n de los campos incorrectos.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> handleValidationException(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        ErrorDTO error = ErrorDTO.builder()
                .codigo("DATOS_INVALIDOS")
                .mensaje(mensaje.isEmpty() ? "Los datos proporcionados no son válidos" : mensaje)
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Traduce el argumento inválido a una respuesta HTTP.
     *
     * @param ex Excepci?n capturada cuyo estado y mensaje se convierten en respuesta.
     *
     * @return Respuesta 400 con el c?digo y mensaje del argumento inv?lido.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDTO> handleIllegalArgumentException(IllegalArgumentException ex) {
        ErrorDTO error = ErrorDTO.builder()
                .codigo("PARAMETROS_INVALIDOS")
                .mensaje(ex.getMessage())
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Genera una respuesta HTTP controlada para los errores no previstos.
     *
     * @param ex Excepci?n capturada cuyo estado y mensaje se convierten en respuesta.
     *
     * @return Respuesta 500 con un c?digo y un mensaje de error interno.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> handleGenericException(Exception ex) {
        ErrorDTO error = ErrorDTO.builder()
                .codigo("ERROR_INTERNO")
                .mensaje("Se produjo un error interno en el servidor: " + ex.getMessage())
                .build();
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
