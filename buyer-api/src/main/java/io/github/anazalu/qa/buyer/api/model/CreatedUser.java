package io.github.anazalu.qa.buyer.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response body after registering a user. Unknown fields are ignored so API additions don't break tests. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CreatedUser(long id, String username, String email) {
}
