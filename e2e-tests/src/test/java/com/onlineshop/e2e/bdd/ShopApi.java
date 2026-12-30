package com.onlineshop.e2e.bdd;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static com.onlineshop.e2e.BaseTest.requestSpec;
import static io.restassured.RestAssured.given;

/**
 * The only place that knows about HTTP. All calls go through the api-gateway.
 * Methods return the raw response; the step definitions decide what outcome is expected.
 * A {@code null} token means "not signed in".
 */
final class ShopApi {

    private ShopApi() {
    }

    static Response register(String username, String password) {
        return request(null).body(credentials(username, password)).post("/auth/register");
    }

    static Response login(String username, String password) {
        return request(null).body(credentials(username, password)).post("/auth/login");
    }

    static Response listItems(String token) {
        return request(token).get("/items");
    }

    static Response searchItems(String token, String description) {
        return request(token).queryParam("description", description).get("/items/search");
    }

    static Response getItem(String token, String id) {
        return request(token).get("/items/{id}", id);
    }

    static Response createItem(String token, Product product) {
        return request(token).body(product.asRequestBody()).post("/items");
    }

    static Response updateItem(String token, String id, Product product) {
        return request(token).body(product.asRequestBody()).put("/items/{id}", id);
    }

    static Response deleteItem(String token, String id) {
        return request(token).delete("/items/{id}", id);
    }

    private static Map<String, String> credentials(String username, String password) {
        return Map.of("username", username, "password", password);
    }

    private static RequestSpecification request(String token) {
        RequestSpecification request = given().spec(requestSpec);
        return token == null ? request : request.header("Authorization", "Bearer " + token);
    }
}
