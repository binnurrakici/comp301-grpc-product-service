package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.List;

/** Deadline test: start the server with -Dproduct.delayMs=3000 (disabled by default). */
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductRepository repository;
    private final long artificialDelayMs;

    public ProductServiceImpl(ProductRepository repository) {
        this(repository, Long.getLong("product.delayMs", 0L));
    }

    public ProductServiceImpl(ProductRepository repository, long artificialDelayMs) {
        this.repository = repository;
        this.artificialDelayMs = artificialDelayMs;
    }

    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {
        try {
            if (artificialDelayMs > 0) {
                Thread.sleep(artificialDelayMs);
            }
            repository.findById(request.getProductId()).ifPresentOrElse(
                    product -> {
                        responseObserver.onNext(product);
                        responseObserver.onCompleted();
                    },
                    () -> responseObserver.onError(Status.NOT_FOUND
                            .withDescription("Product with ID " + request.getProductId() + " was not found")
                            .asRuntimeException()));
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("GetProduct failed: " + e.getMessage())
                    .withCause(e).asRuntimeException());
        }
    }

    @Override
    public void getAvailableProducts(ProductListRequest request,
                                     StreamObserver<ProductListResponse> responseObserver) {
        try {
            responseObserver.onNext(ProductListResponse.newBuilder()
                    .addAllProducts(repository.findAvailable()).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("GetAvailableProducts failed: " + e.getMessage())
                    .withCause(e).asRuntimeException());
        }
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> responseObserver) {
        try {
            List<Product> available = repository.findAvailable();
            for (Product product : available) {
                responseObserver.onNext(product);
                Thread.sleep(300); // makes one-by-one arrival visible
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.CANCELLED.withDescription("Stream interrupted").asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("StreamProducts failed: " + e.getMessage())
                    .withCause(e).asRuntimeException());
        }
    }
}
