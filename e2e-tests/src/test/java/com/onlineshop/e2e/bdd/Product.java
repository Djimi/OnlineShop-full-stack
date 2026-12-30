package com.onlineshop.e2e.bdd;

import java.util.Map;
import java.util.UUID;

record Product(String name, int quantity, String description) {

    /** Unique name and description, so reruns and leftovers never collide. */
    static Product unique(int quantity) {
        String marker = UUID.randomUUID().toString();
        return new Product("BDD product " + marker, quantity, "Created by a BDD scenario " + marker);
    }

    Product withQuantity(int newQuantity) {
        return new Product(name, newQuantity, description);
    }

    Map<String, Object> asRequestBody() {
        return Map.of("name", name, "quantity", quantity, "description", description);
    }
}
