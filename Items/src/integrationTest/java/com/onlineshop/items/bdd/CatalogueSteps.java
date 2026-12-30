package com.onlineshop.items.bdd;

import com.onlineshop.items.domain.event.ItemCreated;
import com.onlineshop.items.domain.event.ItemDeleted;
import com.onlineshop.items.domain.event.ItemDomainEvent;
import com.onlineshop.items.domain.event.ItemUpdated;
import com.onlineshop.items.web.dto.CreateItemRequest;
import com.onlineshop.items.web.dto.ItemResponse;
import com.onlineshop.items.web.dto.UpdateItemRequest;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cucumber creates a new instance for every scenario, so the fields hold the state of
 * one scenario only. Steps drive the service through its public HTTP API.
 */
public class CatalogueSteps {

    private static final String ITEMS = "/api/v1/items";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcClient database;

    @Autowired
    private CucumberSpringConfiguration.Announcements announcements;

    private RestClient api;
    private final Map<String, UUID> productIds = new HashMap<>();
    private ResponseEntity<Map<String, Object>> lastChange;
    private List<String> searchResult;

    @Before
    public void startWithAnEmptyCatalogue() {
        database.sql("TRUNCATE TABLE items").update();
        announcements.clear();
        api = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                // Refusals are expected outcomes here; the steps assert on the status
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> { })
                .build();
    }

    @Given("the catalogue has {string} with {int} in stock")
    public void theCatalogueHas(String name, int stock) {
        addProduct(name, stock, "A " + name);
    }

    @Given("the catalogue has these products:")
    public void theCatalogueHasTheseProducts(DataTable products) {
        products.asMaps().forEach(product -> addProduct(product.get("name"), 1, product.get("description")));
    }

    @When("the shop adds {string} with {int} in stock, described as {string}")
    public void theShopAdds(String name, int stock, String description) {
        addProduct(name, stock, description);
    }

    @When("the stock of {string} is changed to {int}")
    public void theStockIsChanged(String name, int stock) {
        ItemResponse current = find(name).getBody();
        // Only what happens from now on counts as the effect of this change
        announcements.clear();
        lastChange = api.put().uri(ITEMS + "/{id}", productIds.get(name))
                .body(new UpdateItemRequest(current.name(), stock, current.description()))
                .retrieve()
                // A Map fits both outcomes: the updated product or the problem details
                .toEntity(new ParameterizedTypeReference<>() { });
    }

    @When("the shop withdraws {string}")
    public void theShopWithdraws(String name) {
        ResponseEntity<Void> response = api.delete().uri(ITEMS + "/{id}", productIds.get(name))
                .retrieve()
                .toBodilessEntity();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @When("a shopper searches for {string}")
    public void aShopperSearchesFor(String words) {
        searchResult = productNames(ITEMS + "/search?description={words}", words);
    }

    @Then("the catalogue offers {string} with {int} in stock")
    public void theCatalogueOffers(String name, int stock) {
        ResponseEntity<ItemResponse> product = find(name);
        assertThat(product.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(product.getBody().name()).isEqualTo(name);
        assertThat(product.getBody().quantity()).isEqualTo(stock);
    }

    @Then("the catalogue offers {string} with {int} in stock, described as {string}")
    public void theCatalogueOffers(String name, int stock, String description) {
        theCatalogueOffers(name, stock);
        assertThat(find(name).getBody().description()).isEqualTo(description);
    }

    @Then("the change is refused because {string}")
    public void theChangeIsRefused(String reason) {
        assertThat(lastChange.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(lastChange.getBody()).containsEntry("detail", reason);
    }

    @Then("{string} can no longer be found in the catalogue")
    public void canNoLongerBeFound(String name) {
        HttpStatusCode lookup = api.get().uri(ITEMS + "/{id}", productIds.get(name))
                .retrieve()
                .toBodilessEntity()
                .getStatusCode();
        assertThat(lookup).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(productNames(ITEMS)).doesNotContain(name);
    }

    @Then("the shopper is shown exactly these products:")
    public void theShopperIsShownExactly(List<String> names) {
        assertThat(searchResult).containsExactlyInAnyOrderElementsOf(names);
    }

    @Then("the addition of {string} is announced")
    public void theAdditionIsAnnounced(String name) {
        assertAnnounced(ItemCreated.class, name);
    }

    @Then("the change to {string} is announced")
    public void theChangeIsAnnounced(String name) {
        assertAnnounced(ItemUpdated.class, name);
    }

    @Then("the withdrawal of {string} is announced")
    public void theWithdrawalIsAnnounced(String name) {
        assertAnnounced(ItemDeleted.class, name);
    }

    @Then("no change to {string} is announced")
    public void noChangeIsAnnounced(String name) {
        assertThat(announcements.events())
                .extracting(CatalogueSteps::productIdOf)
                .doesNotContain(productIds.get(name));
    }

    private void addProduct(String name, int stock, String description) {
        ResponseEntity<ItemResponse> response = api.post().uri(ITEMS)
                .body(new CreateItemRequest(name, stock, description))
                .retrieve()
                .toEntity(ItemResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        productIds.put(name, response.getBody().id());
    }

    private List<String> productNames(String uri, Object... uriVariables) {
        // exchange() lets the status be checked before the body is read as a list
        return api.get().uri(uri, uriVariables).exchange((request, response) -> {
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            return Arrays.stream(response.bodyTo(ItemResponse[].class)).map(ItemResponse::name).toList();
        });
    }

    private ResponseEntity<ItemResponse> find(String name) {
        return api.get().uri(ITEMS + "/{id}", productIds.get(name))
                .retrieve()
                .toEntity(ItemResponse.class);
    }

    private void assertAnnounced(Class<? extends ItemDomainEvent> type, String name) {
        assertThat(announcements.events())
                .filteredOn(type::isInstance)
                .extracting(CatalogueSteps::productIdOf)
                .containsExactly(productIds.get(name));
    }

    private static UUID productIdOf(ItemDomainEvent event) {
        return switch (event) {
            case ItemCreated created -> created.getItemId().getValue();
            case ItemUpdated updated -> updated.getItemId().getValue();
            case ItemDeleted deleted -> deleted.getItemId().getValue();
        };
    }
}
