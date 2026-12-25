package io.github.anazalu.qa.buyer.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response body of POST /token/: a JWT access token (5 minutes) and a refresh token (1 day). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Tokens(String access, String refresh) {
}
