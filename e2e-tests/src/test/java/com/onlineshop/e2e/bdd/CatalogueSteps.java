package com.onlineshop.e2e.bdd;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class CatalogueSteps {

    private final ScenarioContext context;

    public CatalogueSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("{word} sees products in the catalogue")
    public void seesProductsInTheCatalogue(String person) {
        assertFalse(catalogueOf(person).isEmpty(), "The catalogue should offer at least one product");
    }

    @Then("{word} can open the first one to see its details")
    public void canOpenTheFirstProduct(String person) {
        Map<String, Object> listed = catalogueOf(person).getFirst();

        ShopApi.getItem(token(person), (String) listed.get("id"))
                .then()
                .statusCode(200)
                .body("id", equalTo(listed.get("id")))
                .body("name", equalTo(listed.get("name")));
    }

    @When("{word} adds a product with {int} units in stock")
    public void addsAProduct(String person, int quantity) {
        context.product = Product.unique(quantity);

        context.productId = ShopApi.createItem(token(person), context.product)
                .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    @Then("{word} finds the product by searching for its description")
    public void findsTheProductBySearching(String person) {
        ShopApi.searchItems(token(person), context.product.description())
                .then()
                .statusCode(200)
                .body("id", contains(context.productId));
    }

    @When("{word} changes the stock of the product to {int} units")
    public void changesTheStock(String person, int quantity) {
        context.product = context.product.withQuantity(quantity);

        ShopApi.updateItem(token(person), context.productId, context.product)
                .then()
                .statusCode(200);
    }

    @Then("the catalogue shows {word} {int} units of the product")
    public void theCatalogueShowsUnits(String person, int quantity) {
        ShopApi.getItem(token(person), context.productId)
                .then()
                .statusCode(200)
                .body("name", equalTo(context.product.name()))
                .body("quantity", equalTo(quantity));
    }

    @When("{word} removes the product")
    public void removesTheProduct(String person) {
        ShopApi.deleteItem(token(person), context.productId).then().statusCode(204);
    }

    @Then("the product is no longer available to {word}")
    public void theProductIsNoLongerAvailable(String person) {
        ShopApi.getItem(token(person), context.productId).then().statusCode(404);
        ShopApi.searchItems(token(person), context.product.description())
                .then()
                .statusCode(200)
                .body("$", empty());
    }

    @When("an intruder with a forged sign-in tries to remove the product")
    public void anIntruderTriesToRemoveTheProduct() {
        context.attempt = ShopApi.deleteItem("forged-token-that-was-never-issued", context.productId);
    }

    @Then("the intruder is refused access")
    public void theIntruderIsRefusedAccess() {
        context.attempt.then().statusCode(401);
    }

    private List<Map<String, Object>> catalogueOf(String person) {
        return ShopApi.listItems(token(person))
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("$");
    }

    private String token(String person) {
        return context.account(person).token;
    }
}
