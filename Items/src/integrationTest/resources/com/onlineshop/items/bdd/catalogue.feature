Feature: Product catalogue
  The shop keeps a catalogue of the products it sells,
  so that shoppers only ever see accurate products and stock levels.

  Scenario: A new product appears in the catalogue
    When the shop adds "Laptop" with 15 in stock, described as "Lightweight business laptop"
    Then the catalogue offers "Laptop" with 15 in stock, described as "Lightweight business laptop"
    And the addition of "Laptop" is announced

  Scenario: Restocking a product
    Given the catalogue has "Mouse" with 5 in stock
    When the stock of "Mouse" is changed to 50
    Then the catalogue offers "Mouse" with 50 in stock
    And the change to "Mouse" is announced

  Scenario: Stock can never become negative
    Given the catalogue has "Keyboard" with 3 in stock
    When the stock of "Keyboard" is changed to -1
    Then the change is refused because "Quantity cannot be negative"
    And the catalogue offers "Keyboard" with 3 in stock
    And no change to "Keyboard" is announced

  Scenario: A withdrawn product is no longer offered
    Given the catalogue has "Monitor" with 25 in stock
    When the shop withdraws "Monitor"
    Then "Monitor" can no longer be found in the catalogue
    And the withdrawal of "Monitor" is announced

  Scenario: Shoppers find products by their description, ignoring capitalisation
    Given the catalogue has these products:
      | name     | description                       |
      | Mouse    | Wireless optical mouse            |
      | Headset  | Headset with a wireless receiver  |
      | Keyboard | Mechanical keyboard with a cable  |
    When a shopper searches for "WIRELESS"
    Then the shopper is shown exactly these products:
      | Mouse   |
      | Headset |
