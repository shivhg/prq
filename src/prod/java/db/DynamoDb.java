package db;

import java.util.HashMap;
import java.util.Map;

import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;

public class DynamoDb {
  private static final String TABLE_NAME = "partisia_contract_type_prod";

  software.amazon.awssdk.services.dynamodb.DynamoDbClient dynamoDbClient;

  public DynamoDb(software.amazon.awssdk.services.dynamodb.DynamoDbClient dynamoDbClient) {
    this.dynamoDbClient = dynamoDbClient;
  }

  public String getContractType(String contractAddress) {
    Map<String, AttributeValue> keyToGet = new HashMap<>();
    keyToGet.put("contract_address", AttributeValue.builder().s(contractAddress).build());


    GetItemRequest request = GetItemRequest.builder()
      .key(keyToGet)
      .tableName(TABLE_NAME)
      .build();
    var response = dynamoDbClient.getItem(request);
    if (response != null && !response.item().isEmpty()) {
      AttributeValue type = response.item().get("type");
      if (!(type == null)) {
        return type.s();
      }
    }
    return null;
  }

  public boolean putContractType(String CONTRACT_ADDRESS, String CONTRACT_TYPE) {
    Map<String, AttributeValue> itemValues = new HashMap<>();
    itemValues.put("contract_address", AttributeValue.builder().s(CONTRACT_ADDRESS).build());
    itemValues.put("type", AttributeValue.builder().s(CONTRACT_TYPE).build());

    PutItemRequest request = PutItemRequest.builder()
      .tableName(TABLE_NAME)
      .item(itemValues)
      .build();

    try {
      dynamoDbClient.putItem(request);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

}
