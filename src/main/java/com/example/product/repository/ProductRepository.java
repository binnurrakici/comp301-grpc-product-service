package com.example.product.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.product.Product;

public class ProductRepository {

    private final Map<Integer, Product> products = new LinkedHashMap<>();

    public ProductRepository() {
        add(1, "Wireless Mouse", "Ergonomic 2.4 GHz wireless mouse", 24.99, true, "Electronics", 4.5f);
        add(2, "Mechanical Keyboard", "Tenkeyless keyboard with brown switches", 89.90, true, "Electronics", 4.7f);
        add(3, "Noise-Cancelling Headphones", "Over-ear Bluetooth headphones", 199.00, false, "Electronics", 4.6f);
        add(4, "Clean Code", "A handbook of agile software craftsmanship", 39.50, true, "Books", 4.8f);
        add(5, "Design Patterns", "Elements of reusable object-oriented software", 49.00, false, "Books", 4.4f);
        add(6, "Ceramic Coffee Mug", "350 ml stoneware mug", 12.00, true, "Home", 4.2f);
        add(7, "Desk Lamp", "LED desk lamp with adjustable brightness", 34.75, true, "Home", 4.3f);
        add(8, "Leather Laptop Sleeve", "Protective sleeve for 14-inch laptops", 29.99, true, "Accessories", 4.1f);
        add(9, "USB-C Hub", "7-in-1 USB-C adapter", 45.00, false, "Accessories", 3.9f);
    }

    private void add(int id, String name, String description, double price,
                     boolean available, String category, float rating) {
        products.put(id, Product.newBuilder()
                .setProductId(id).setName(name).setDescription(description)
                .setPrice(price).setAvailable(available).setCategory(category)
                .setRating(rating).build());
    }

    public Optional<Product> findById(int productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public List<Product> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(products.values()));
    }

    public List<Product> findAvailable() {
        return products.values().stream().filter(Product::getAvailable).toList();
    }
}
