package com.example.product.client;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(HOST, PORT).usePlaintext().build();
        try {
            ProductServiceGrpc.ProductServiceBlockingStub stub = ProductServiceGrpc.newBlockingStub(channel);

            section("Task 4.1 - GetProduct (existing IDs)");
            for (int id : new int[]{1, 4, 7}) {
                printProduct(stub.getProduct(ProductRequest.newBuilder().setProductId(id).build()));
            }

            section("Task 4.1 - GetAvailableProducts");
            ProductListResponse response = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                    .getAvailableProducts(ProductListRequest.getDefaultInstance());
            System.out.println("Available products: " + response.getProductsCount());
            response.getProductsList().forEach(ProductClient::printProduct);

            section("Task 4.2 - NOT_FOUND for unknown ID");
            try {
                stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(999).build());
                System.out.println("Unexpected: product 999 was returned");
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                    System.out.println("Verified NOT_FOUND: " + e.getStatus().getDescription());
                } else {
                    System.out.println("Unexpected status: " + e.getStatus());
                }
            }

            section("Task 4.3 - GetProduct with 2-second deadline");
            try {
                Product product = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(2).build());
                System.out.println("Completed within deadline:");
                printProduct(product);
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                    System.out.println("Handled DEADLINE_EXCEEDED: server did not answer within 2 seconds");
                } else {
                    System.out.println("Unexpected status: " + e.getStatus());
                }
            }

            section("Task 4.4 - StreamProducts");
            try {
                Iterator<Product> stream = stub.withDeadlineAfter(10, TimeUnit.SECONDS)
                        .streamProducts(ProductListRequest.getDefaultInstance());
                int count = 0;
                while (stream.hasNext()) {
                    Product product = stream.next();
                    count++;
                    System.out.print("[received #" + count + "] ");
                    printProduct(product);
                }
                System.out.println("Stream completed, " + count + " products received.");
            } catch (StatusRuntimeException e) {
                System.out.println("Stream failed: " + e.getStatus());
            }

            section("Task 5.1 - Serialization");
            ProductRequest request = ProductRequest.newBuilder().setProductId(150).build();
            byte[] data = request.toByteArray();
            System.out.print("Serialized bytes: ");
            for (byte value : data) {
                System.out.printf("%02X ", value & 0xFF);
            }
            System.out.println();
            ProductRequest decoded = ProductRequest.parseFrom(data);
            System.out.println("Decoded productId: " + decoded.getProductId()
                    + (decoded.getProductId() == 150 ? " (verified)" : " (MISMATCH)"));
        } finally {
            channel.shutdown();
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
            System.out.println("\nChannel closed.");
        }
    }

    private static void printProduct(Product p) {
        System.out.printf("#%d %-28s | %-11s | %8.2f | %-11s | rating %.1f | %s%n",
                p.getProductId(), p.getName(), p.getCategory(), p.getPrice(),
                p.getAvailable() ? "available" : "unavailable", p.getRating(), p.getDescription());
    }

    private static void section(String title) {
        System.out.println("\n=== " + title + " ===");
    }
}
