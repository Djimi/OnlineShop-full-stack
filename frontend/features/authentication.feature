Feature: Customer account
  Only signed-in customers can browse the collection.

  Scenario: A visitor lands on the product they asked for after signing in
    Given the shop sells:
      | product           | in stock | description              |
      | Walnut Desk Tray  | 7        | Keeps pens in one place. |
    And Maria has an account
    When a visitor follows a link to the "Walnut Desk Tray"
    Then they are asked to sign in
    When Maria signs in
    Then she sees the details of the "Walnut Desk Tray"
    And the shop greets "maria"

  Scenario: A wrong password does not let anyone in
    Given Maria has an account
    And a visitor is on the sign-in page
    When they sign in as "maria" with the password "not-her-password"
    Then they are told "Invalid username or password"
    And they are still asked to sign in

  Scenario: A new customer creates an account
    Given a visitor is on the create-account page
    When they create the account "newcomer" with the password "correct-horse"
    Then they are told "Welcome newcomer. Please sign in."
    And they are asked to sign in
    When they sign in as "newcomer" with the password "correct-horse"
    Then the shop greets "newcomer"

  Scenario: A shopper whose session expired continues where she was
    Given the shop sells:
      | product           | in stock | description              |
      | Walnut Desk Tray  | 7        | Keeps pens in one place. |
    And Maria is signed in
    And she is browsing the collection
    When her session expires
    And she views the details of the "Walnut Desk Tray"
    Then they are asked to sign in
    When Maria signs in
    Then she sees the details of the "Walnut Desk Tray"
