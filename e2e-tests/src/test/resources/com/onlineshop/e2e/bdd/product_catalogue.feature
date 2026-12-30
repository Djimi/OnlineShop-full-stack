Feature: Product catalogue for signed-in users
  Signed-in users browse and maintain one shared catalogue.
  Anyone who is not signed in is kept out.

  Scenario: A new shopper signs up and browses the catalogue
    Given Sam has created a new account
    When Sam signs in
    Then Sam sees products in the catalogue
    And Sam can open the first one to see its details

  # Deliberately one long journey with several When/Then pairs: the point is that each
  # change to the same product is visible afterwards.
  Scenario: A product is maintained from listing to removal
    Given Maria is a signed-in user
    When Maria adds a product with 5 units in stock
    Then Maria finds the product by searching for its description
    When Maria changes the stock of the product to 2 units
    Then the catalogue shows Maria 2 units of the product
    When Maria removes the product
    Then the product is no longer available to Maria

  Scenario: A product added by one user is offered to other users
    Given Maria is a signed-in user
    And Sam is a signed-in user
    When Maria adds a product with 7 units in stock
    Then Sam finds the product by searching for its description
    And the catalogue shows Sam 7 units of the product

  Scenario: A wrong password does not let anyone in
    Given Sam has created a new account
    When Sam tries to sign in with a wrong password
    Then the sign-in is refused
    And no session is handed out

  Scenario: A forged sign-in cannot remove a product
    Given Maria is a signed-in user
    And Maria adds a product with 3 units in stock
    When an intruder with a forged sign-in tries to remove the product
    Then the intruder is refused access
    And the catalogue shows Maria 3 units of the product
