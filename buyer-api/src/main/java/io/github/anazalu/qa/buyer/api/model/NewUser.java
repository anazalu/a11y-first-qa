package io.github.anazalu.qa.buyer.api.model;

import io.github.anazalu.qa.core.data.TestData;

/** Request body for POST /register/. OrderFlow users log in with their username, not their e-mail. */
public record NewUser(String username, String email, String password) {

    public static NewUser random() {
        return new NewUser("qa_" + TestData.uniqueId(), TestData.uniqueEmail(), TestData.password());
    }
}
