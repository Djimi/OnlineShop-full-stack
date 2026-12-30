package com.onlineshop.e2e.bdd;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * State shared between step classes. PicoContainer creates a new instance for every scenario,
 * which keeps scenarios independent.
 */
public class ScenarioContext {

    private final Map<String, Account> accounts = new HashMap<>();

    Product product;
    /** Id of the product this scenario added, kept so that it can be cleaned up. */
    String productId;
    /** Response to the last attempt that is expected to be refused. */
    Response attempt;

    void remember(String person, Account account) {
        accounts.put(person, account);
    }

    Account account(String person) {
        Account account = accounts.get(person);
        if (account == null) {
            throw new IllegalStateException("No account was created for " + person);
        }
        return account;
    }

    String anySignedInToken() {
        return accounts.values().stream()
                .map(account -> account.token)
                .filter(Objects::nonNull)
                .findAny()
                .orElse(null);
    }

    static final class Account {
        final String username;
        final String password;
        String token;

        Account(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }
}
