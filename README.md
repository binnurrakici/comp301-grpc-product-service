# COMP301 – gRPC Product Service

COMP301 Software Architectures – *Building a gRPC-Based Product Service* laboratory.

| | |
|---|---|
| Student name(s) | Binnur Sabriye Sultan RAKICI  |
| Student number(s) |20232905022 |
| Host / port | `localhost:9090` |

## Prerequisites

- JDK 21
- Maven 3.9.x

## Build

```bash
mvn clean compile
```

## Run (two terminals, project root)

```bash
# Terminal 1 – server
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"

# Terminal 2 – client
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
```

The client runs, in order: three `GetProduct` calls (IDs 1, 4, 7), `GetAvailableProducts`, a `NOT_FOUND` check (ID 999), a `GetProduct` call with a 2-second deadline, `StreamProducts` (each product printed as it arrives) and the serialization demo.

### Deadline test (Task 4.3)

The artificial delay is disabled by default. To see `DEADLINE_EXCEEDED`, start the server with a 3-second delay on `GetProduct`:

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer" -Dproduct.delayMs=3000
```

The Task 4.3 call uses `withDeadlineAfter(2, TimeUnit.SECONDS)` and the client prints `Handled DEADLINE_EXCEEDED: server did not answer within 2 seconds`. Restart the server without the flag for the normal demonstration.

## Implementation summary

- `product.proto` – package `product`, Java package `com.example.product`, `java_multiple_files = true`, outer class `ProductProto`. Messages `Product`, `ProductRequest`, `ProductListRequest` (empty) and `ProductListResponse` (`repeated Product`). Service `ProductService` with `GetProduct`, `GetAvailableProducts` and server-streaming `StreamProducts`.
- `ProductRepository` – in-memory `LinkedHashMap` with 9 products across Electronics, Books, Home and Accessories; 6 available, 3 unavailable.
- `ProductServiceImpl` – extends `ProductServiceGrpc.ProductServiceImplBase`; unknown IDs return `NOT_FOUND`; failures are reported with `onError()`.
- `ProductServer` – listens on port 9090 with a graceful shutdown hook.
- `ProductClient` – blocking stub, `StatusRuntimeException` handling, 2-second deadline, iterator-based streaming, channel closed in `finally`.

## Task 5.1 – Serialization output

```
Serialized bytes: 08 96 01
Decoded productId: 150 (verified)
```

`08` = field 1, wire type 0 (varint); `96 01` = 150 encoded as a varint (22 + 1 × 128).

## Task 5.2 – Schema evolution

`float rating = 7;` was added to `Product` using the next unused field number. Existing field numbers 1–6 were not changed. All sample products have a rating and the client displays it.

## Incomplete features

None.