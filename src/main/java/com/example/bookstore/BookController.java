package com.example.bookstore;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BookController {

    private final JdbcTemplate jdbc;

    public BookController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Book(String isbn, String title, String authorName, BigDecimal retailPrice) {}

    @GetMapping("/books")
    public List<Book> listBooks() {
        return jdbc.query(
            "SELECT isbn, title, author_name, retail_price FROM dbo.Books ORDER BY isbn",
            (rs, i) -> new Book(
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getString("author_name"),
                rs.getBigDecimal("retail_price")
            )
        );
    }

    @GetMapping("/tables")
    public Map<String, Long> tableCounts() {
        return Map.of(
            "authors",     jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Authors",     Long.class),
            "books",       jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Books",       Long.class),
            "customers",   jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Customers",   Long.class),
            "orders",      jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Orders",      Long.class),
            "order_lines", jdbc.queryForObject("SELECT COUNT(*) FROM dbo.order_lines", Long.class),
            "publishers",  jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Publishers",  Long.class),
            "sources",     jdbc.queryForObject("SELECT COUNT(*) FROM dbo.Sources",     Long.class)
        );
    }
}
