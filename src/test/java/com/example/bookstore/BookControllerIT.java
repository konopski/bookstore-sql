package com.example.bookstore;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:booktest;MODE=MSSQLServer;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS dbo"
})
class BookControllerIT {

    @Autowired
    TestRestTemplate rest;

    @Test
    void tableCountsAllPopulatedAfterLiquibaseInit() {
        ResponseEntity<Map<String, Long>> response = rest.exchange(
            "/api/tables", HttpMethod.GET, null,
            new ParameterizedTypeReference<Map<String, Long>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Map<String, Long> counts = response.getBody();
        assertThat(counts).isNotNull();
        assertThat(counts).containsKeys(
            "authors", "books", "customers", "orders", "order_lines", "publishers", "sources");
        assertThat(counts.values()).allSatisfy(c -> assertThat(c).isPositive());
    }

    @Test
    void booksEndpointReturnsRealBookRowsFromH2() {
        ResponseEntity<List<BookController.Book>> response = rest.exchange(
            "/api/books", HttpMethod.GET, null,
            new ParameterizedTypeReference<List<BookController.Book>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<BookController.Book> books = response.getBody();
        assertThat(books).isNotNull().isNotEmpty();
        assertThat(books).allSatisfy(b -> {
            assertThat(b.isbn()).isNotBlank();
            assertThat(b.title()).isNotBlank();
        });
    }
}
