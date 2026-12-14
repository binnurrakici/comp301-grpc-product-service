package com.example.product.server;

import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.util.concurrent.TimeUnit;

public class ProductServer {

    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        ProductRepository repository = new ProductRepository();
        ProductServiceImpl service = new ProductServiceImpl(repository);

        Server server = ServerBuilder.forPort(PORT).addService(service).build().start();
        System.out.println("ProductServer started, listening on port " + PORT);

        long delay = Long.getLong("product.delayMs", 0L);
        if (delay > 0) {
            System.out.println("WARNING: artificial delay of " + delay + " ms enabled for GetProduct");
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down ProductServer...");
            server.shutdown();
            try {
                if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                    server.shutdownNow();
                }
            } catch (InterruptedException e) {
                server.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }));

        server.awaitTermination();
    }
}
