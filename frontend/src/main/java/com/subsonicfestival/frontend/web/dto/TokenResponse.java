package com.subsonicfestival.frontend.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Respuesta de {@code POST /v1/auth/login}.
 *
 * @param accessToken valor de accessToken asociado al tipo TokenResponse.
 * @param tokenType valor de tokenType asociado al tipo TokenResponse.
 * @param expiresIn valor de expiresIn asociado al tipo TokenResponse.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TokenResponse(String accessToken, String tokenType, int expiresIn) {
}
