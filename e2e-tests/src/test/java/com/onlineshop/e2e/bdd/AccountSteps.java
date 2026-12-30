package com.onlineshop.e2e.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Locale;
import java.util.UUID;

import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

public class AccountSteps {

    private final ScenarioContext context;

    public AccountSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("{word} has created a new account")
    public void hasCreatedANewAccount(String person) {
        String suffix = UUID.randomUUID().toString().substring(0, 12);
        var account = new ScenarioContext.Account(
                person.toLowerCase(Locale.ROOT) + "_" + suffix, UUID.randomUUID().toString());

        ShopApi.register(account.username, account.password).then().statusCode(201);

        context.remember(person, account);
    }

    @When("{word} signs in")
    public void signsIn(String person) {
        var account = context.account(person);

        account.token = ShopApi.login(account.username, account.password)
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract()
                .path("token");
    }

    @When("{word} tries to sign in with a wrong password")
    public void triesToSignInWithAWrongPassword(String person) {
        var account = context.account(person);

        context.attempt = ShopApi.login(account.username, "wrong-" + account.password);
    }

    @Then("the sign-in is refused")
    public void theSignInIsRefused() {
        context.attempt.then().statusCode(401);
    }

    @Then("no session is handed out")
    public void noSessionIsHandedOut() {
        context.attempt.then().body("token", nullValue());
    }

    @Given("{word} is a signed-in user")
    public void isASignedInUser(String person) {
        hasCreatedANewAccount(person);
        signsIn(person);
    }
}
