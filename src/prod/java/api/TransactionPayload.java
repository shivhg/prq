package api;

public record TransactionPayload(String eventId, String shardId, String transactionPayload, boolean isEvent) {}
