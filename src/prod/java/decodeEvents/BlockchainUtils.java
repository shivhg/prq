package decodeEvents;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.HexFormat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.partisiablockchain.BlockchainAddress;
import com.partisiablockchain.language.TransactionAndEventDeserializationGenerated;

public class BlockchainUtils {
  public static DecodedContract decodeEventPayload(String payloadStr) {
    var payload = Base64.getDecoder().decode(payloadStr);
    var event = TransactionAndEventDeserializationGenerated.ExecutableEvent.deserialize(payload);
    if (!(event.eventTransaction().innerEvent().getClass().getSimpleName().equals("Transaction"))) {
      return new DecodedContract(null, "");
    }
    var transaction = (TransactionAndEventDeserializationGenerated.InnerEvent.Transaction) event.eventTransaction().innerEvent();
    var interact = (TransactionAndEventDeserializationGenerated.Transaction.InteractContract) transaction.innerTransaction().transaction();
    TransactionAndEventDeserializationGenerated.InteractWithContractTransaction interactWithContractTransaction = interact.interactWithContractTransaction();
    var rpcPayload = interactWithContractTransaction.payload();
    String formattedPayload = HexFormat.of().formatHex(rpcPayload);
    return new DecodedContract(interactWithContractTransaction.contractId(), formattedPayload);
  }

  public static DecodedContract decodeTransactionPayload(String payloadStr) {
    var payload = Base64.getDecoder().decode(payloadStr);
    var transaction = TransactionAndEventDeserializationGenerated.SignedTransaction.deserialize(payload);
    var txInner = transaction.innerPart();

    String formattedPayload = HexFormat.of().formatHex(txInner.transaction().payload());
    return new DecodedContract(txInner.transaction().contractId(), formattedPayload);
  }

  public record DecodedContract(BlockchainAddress contractAddress, String payload) {
  }

  public static String getAbi(String contractAddress) {
    String url = "http://34.145.182.185:8080/chain/contracts/"+contractAddress;

    String responseBody = null;
    String abi = null;
    try {
      // Create a client
      HttpClient client = HttpClient.newHttpClient();

      // Create a request
      HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(url))
        .GET() // GET is default and optional
        .build();

      // Send the request and receive the response
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      // Assuming the ABI information is in the response body
      // You might need to parse this response string to JSON and extract the ABI part
      responseBody = response.body();
      System.out.println("Response Body: " + responseBody);
      System.out.println("Contract: " + contractAddress);
      System.out.println("Status Code: " + response.statusCode());

      ObjectMapper mapper = new ObjectMapper();
      JsonNode rootNode = mapper.readTree(responseBody);

      // Assuming the structure of your JSON and you want to extract the "abi" part
      JsonNode abiNode = rootNode.path("abi");
      abi = abiNode.asText();

      // TODO: Extract and use the ABI from responseBody
      // This will depend on the format of the response. If it's JSON, use a JSON parser like Jackson or Gson to parse and extract the ABI part.

    } catch (Exception e) {
      e.printStackTrace();
    }
    return abi;
  }
}

