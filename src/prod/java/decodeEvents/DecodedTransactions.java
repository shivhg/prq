package decodeEvents;

import com.fasterxml.jackson.databind.JsonNode;

public class DecodedTransactions<T> {
  private String eventId;
  private String shardId;
  private String contractType;

  public String getContractAddress() {
    return contractAddress;
  }

  public void setContractAddress(String contractAddress) {
    this.contractAddress = contractAddress;
  }

  private String contractAddress;
  private String eventType;
  private T decodedArguments;

  public DecodedTransactions(T decodedArguments) {
    this.decodedArguments = decodedArguments;
  }

  public String getEventId() {
    return eventId;
  }

  public String getShardId() {
    return shardId;
  }

  public String getContractType() {
    return contractType;
  }

  public String getEventType() {
    return eventType;
  }

  public T getDecodedArguments() {
    return decodedArguments;
  }

  public DecodedTransactions(String eventType, T decodedArguments) {
    this.eventType = eventType;
    this.decodedArguments = decodedArguments;
  }

  public DecodedTransactions(String eventType) {
    this.eventType = eventType;
  }

  public void setEventId(String eventId) {
    this.eventId = eventId;
  }

  public void setShardId(String shardId) {
    this.shardId = shardId;
  }

  public void setContractType(String contractType) {
    this.contractType = contractType;
  }

  public void setEventType(String eventType) {
    this.eventType = eventType;
  }

  public void setDecodedArguments(T decodedArguments) {
    this.decodedArguments = decodedArguments;
  }

  // Getters and setters

}
