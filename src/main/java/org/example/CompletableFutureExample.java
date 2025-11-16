package org.example;

import java.util.concurrent.*;
import java.util.*;

public class CompletableFutureExample {

    static ExecutorService executor = Executors.newFixedThreadPool(5);

    public static void main(String[] args) {

        // 1. supplyAsync: fetch user
        CompletableFuture<User> userFuture =
                CompletableFuture.supplyAsync(() -> fetchUser(1), executor);

        // 2. thenApply: transform user
        CompletableFuture<String> userNameFuture =
                userFuture.thenApply(user -> user.name.toUpperCase());

        // 3. runAsync: log event (fire-and-forget)
        CompletableFuture<Void> logFuture =
                CompletableFuture.runAsync(() -> log("Fetching dashboard..."), executor);

        // 4. thenCompose: chain async call
        CompletableFuture<List<Order>> orderFuture =
                userFuture.thenCompose(user ->
                        CompletableFuture.supplyAsync(() -> fetchOrders(user.id), executor)
                );

        // 5. another independent async task
        CompletableFuture<List<String>> recFuture =
                CompletableFuture.supplyAsync(() -> fetchRecommendations(), executor);

        // 6. thenCombine: combine results of two futures
        CompletableFuture<Dashboard> dashboardFuture =
                orderFuture.thenCombine(recFuture, (orders, recs) -> {
                    return new Dashboard(orders, recs);
                });

        // 7. thenAcceptBoth: act when two futures ready (user + dashboard)
        CompletableFuture<Void> printFuture =
                userNameFuture.thenAcceptBoth(dashboardFuture, (name, dash) -> {
                    System.out.println("User: " + name);
                    System.out.println(dash);
                });

        // 8. applyToEither: whichever completes first wins
        CompletableFuture<String> fastMessage =
                userNameFuture.applyToEither(recFuture.thenApply(recs -> "Recs Ready"),
                        msg -> "First Ready: " + msg);

        // 9. handle: recover from exception
        CompletableFuture<Dashboard> safeDashboard =
                dashboardFuture.handle((dash, ex) -> {
                    if (ex != null) {
                        System.out.println("Error occurred: " + ex.getMessage());
                        return new Dashboard(Collections.emptyList(), Collections.emptyList());
                    }
                    return dash;
                });

        // 10. whenComplete: do something whether success or failure
        safeDashboard.whenComplete((dash, ex) -> {
            System.out.println("Dashboard build completed.");
        });

        // 11. allOf: wait for everything
        CompletableFuture<Void> all =
                CompletableFuture.allOf(userFuture, orderFuture, recFuture, printFuture, logFuture);

        // 12. anyOf: proceed when at least one finishes
        CompletableFuture<Object> any =
                CompletableFuture.anyOf(fastMessage, recFuture);

        // 13. Manual completion fallback
        CompletableFuture<String> manualFuture = new CompletableFuture<>();
        if (new Random().nextBoolean()) {
            manualFuture.complete("Manual OK");
        } else {
            manualFuture.completeExceptionally(new RuntimeException("Manual error"));
        }

        // 14. exceptionally: fallback value
        CompletableFuture<String> safeManual =
                manualFuture.exceptionally(ex -> "Manual Fallback");

        // 15. join: final blocking get
        System.out.println("Fast message: " + fastMessage.join());
        System.out.println("Manual result: " + safeManual.join());

        all.join(); // wait for all tasks

        executor.shutdown();
    }

    // === Mock methods ===

    static User fetchUser(int id) {
        sleep(300);
        return new User(id, "john doe");
    }

    static List<Order> fetchOrders(int userId) {
        sleep(200);
        return List.of(new Order("Laptop"), new Order("Mouse"));
    }

    static List<String> fetchRecommendations() {
        sleep(150);
        return List.of("Buy keyboard", "Buy headphones");
    }

    static void log(String msg) {
        System.out.println("[LOG] " + msg);
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (Exception ignored) {}
    }

    // === Data classes ===

    static class User {
        int id; String name;
        User(int id, String name) { this.id = id; this.name = name; }
    }

    static class Order {
        String item;
        Order(String item) { this.item = item; }
    }

    static class Dashboard {
        List<Order> orders;
        List<String> recommendations;
        Dashboard(List<Order> o, List<String> r) {
            this.orders = o; this.recommendations = r;
        }
        public String toString() {
            return "Orders=" + orders.size() +
                    ", Recs=" + recommendations.size();
        }
    }
}
