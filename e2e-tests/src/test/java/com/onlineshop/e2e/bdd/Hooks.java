package com.onlineshop.e2e.bdd;

import com.onlineshop.e2e.BaseTest;
import io.cucumber.java.After;
import io.cucumber.java.BeforeAll;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

public class Hooks {

    private final ScenarioContext context;

    public Hooks(ScenarioContext context) {
        this.context = context;
    }

    @BeforeAll
    public static void configureHttpClient() {
        BaseTest.setupRestAssured();
    }

    /**
     * Runs after every scenario, passed or failed. "Not found" is fine: the scenario may
     * already have removed the product.
     */
    @After
    public void removeLeftoverProduct() {
        if (context.productId != null) {
            ShopApi.deleteItem(context.anySignedInToken(), context.productId)
                    .then()
                    .statusCode(anyOf(is(204), is(404)));
        }
    }
}
