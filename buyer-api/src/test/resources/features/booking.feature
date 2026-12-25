@api
Feature: Booking a delivery slot
  The buyer's part of the order life cycle: a cart becomes a booked order.
  new (cart) -> booked -> confirmed -> delivered

  @smoke
  Scenario: A buyer books a free delivery slot
    Given a buyer with a product in the cart
    When the buyer books a free delivery slot
    Then the API responds with status 200
    And the order has the status "booked"
    And the order keeps its product and the chosen delivery slot
