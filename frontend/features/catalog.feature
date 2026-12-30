Feature: Product catalog
  Signed-in customers can find products.

  Background:
    Given the shop sells:
      | product          | in stock | description                |
      | Walnut Desk Tray | 7        | Keeps pens in one place.   |
      | Linen Apron      | 0        | A sturdy kitchen apron.    |
      | Maren Carafe     | 3        | Hand-blown glass, kitchen. |
      | Kitchen Timer    | 0        | Counts down the minutes.   |
    And Maria is signed in

  Scenario: A shopper narrows the collection to what she can buy
    When she opens the collection
    And she searches for "kitchen"
    Then she sees exactly these products:
      | Linen Apron   |
      | Maren Carafe  |
      | Kitchen Timer |
    When she shows only products in stock
    Then she sees exactly these products:
      | Maren Carafe |
