
package com.reliableblackjack.server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class MetricsCollector {

    private long totalRequests;
    private long executedOperations;
    private long hitExecuted;
    private long standExecuted;
    private long duplicateRequests;
    private long completedGames;

    private long totalLatencyNanos;
    private long maxLatencyNanos;

    public synchronized void recordRequest() {
        totalRequests++;
    }

    public synchronized void recordExecution(String operation) {
        executedOperations++;

        if ("HIT".equals(operation)) {
            hitExecuted++;
        } else if ("STAND".equals(operation)) {
            standExecuted++;
        }
    }

    public synchronized void recordDuplicate() {
        duplicateRequests++;
    }

    public synchronized void recordCompletedGame() {
        completedGames++;
    }

    public synchronized void recordLatency(long latencyNanos) {
        totalLatencyNanos += latencyNanos;

        if (latencyNanos > maxLatencyNanos) {
            maxLatencyNanos = latencyNanos;
        }
    }

    public synchronized void writeCsv(
            Path output,
            boolean idempotencyEnabled,
            long delayMillis
    ) throws IOException {

        Path parent = output.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        boolean writeHeader = !Files.exists(output)
                || Files.size(output) == 0;

        double averageLatencyMillis = totalRequests == 0
                ? 0
                : totalLatencyNanos / 1_000_000.0 / totalRequests;

        double maxLatencyMillis =
                maxLatencyNanos / 1_000_000.0;

        StringBuilder csv = new StringBuilder();

        if (writeHeader) {
            csv.append(
                    "idempotency,delay_ms,total_requests,"
                    + "executed_operations,hit_executed,"
                    + "stand_executed,duplicate_requests,"
                    + "completed_games,average_latency_ms,"
                    + "max_latency_ms\n"
            );
        }

        csv.append(idempotencyEnabled).append(",");
        csv.append(delayMillis).append(",");
        csv.append(totalRequests).append(",");
        csv.append(executedOperations).append(",");
        csv.append(hitExecuted).append(",");
        csv.append(standExecuted).append(",");
        csv.append(duplicateRequests).append(",");
        csv.append(completedGames).append(",");
        csv.append(String.format(
                java.util.Locale.US, "%.2f", averageLatencyMillis
        )).append(",");
        csv.append(String.format(
                java.util.Locale.US, "%.2f", maxLatencyMillis
        )).append("\n");

        Files.writeString(
                output,
                csv.toString(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }
}
