package com.onlineshop.items.bdd;

import com.onlineshop.items.domain.event.ItemDomainEvent;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.event.TransactionalEventListener;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The component under test: the whole Items service on a random port, backed by a real
 * PostgreSQL. The schema comes from the same script docker compose uses, so Hibernate
 * validates against it as in a real deployment. Items calls no other service, so there
 * is nothing to stub.
 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CucumberSpringConfiguration {

    @TestConfiguration(proxyBeanMethods = false)
    static class Infrastructure {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:18-alpine")
                    .withCopyFileToContainer(
                            MountableFile.forHostPath("init-db/01-schema.sql"),
                            "/docker-entrypoint-initdb.d/01-schema.sql");
        }

        @Bean
        Announcements announcements() {
            return new Announcements();
        }
    }

    /** Records the domain events the service publishes once a change is committed. */
    static class Announcements {

        private final List<ItemDomainEvent> events = new CopyOnWriteArrayList<>();

        @TransactionalEventListener
        void record(ItemDomainEvent event) {
            events.add(event);
        }

        List<ItemDomainEvent> events() {
            return new ArrayList<>(events);
        }

        void clear() {
            events.clear();
        }
    }
}
