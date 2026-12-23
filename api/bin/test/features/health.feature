@api
Feature: API health
  The backend and its database must work before any other test makes sense.
  OrderFlow has no health endpoint, and every endpoint except registration and login needs a token,
  so a new user lists the products.

  @smoke
  Scenario: The API is up
    Given a registered user created through the API
    When the user requests the product list through the API
    Then the API responds with status 200
