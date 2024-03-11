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
  static final String BLOCKCHAIN_NODE_ENDPOINT = "http://34.145.182.185:8080";
  public static DecodedContract decodeEventPayload(String payloadStr) {
    var payload = Base64.getDecoder().decode(payloadStr);
    var event = TransactionAndEventDeserializationGenerated.ExecutableEvent.deserialize(payload);
    if (!(event.eventTransaction().innerEvent().getClass().getSimpleName().equals("Transaction"))) {
      return new DecodedContract(null, "");
    }

    TransactionAndEventDeserializationGenerated.Transaction.InteractContract interact = null;
    var transaction = (TransactionAndEventDeserializationGenerated.InnerEvent.Transaction) event.eventTransaction().innerEvent();
    if(transaction.innerTransaction().transaction().getClass().getSimpleName().equals("DeployContract")) {
        var interact2 = (TransactionAndEventDeserializationGenerated.Transaction.DeployContract) transaction.innerTransaction().transaction();
      TransactionAndEventDeserializationGenerated.CreateContractTransaction contractTransaction = interact2.createContractTransaction();
      var contractAddress = contractTransaction.address();

      return new DecodedContract(contractAddress, Base64.getEncoder().encodeToString(contractTransaction.abi()), true);
    }

    interact = (TransactionAndEventDeserializationGenerated.Transaction.InteractContract)
      transaction.innerTransaction().transaction();
    TransactionAndEventDeserializationGenerated.InteractWithContractTransaction
      interactWithContractTransaction = interact.interactWithContractTransaction();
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

  public record DecodedContract(BlockchainAddress contractAddress, String payload, Boolean isNewContract) {
    public DecodedContract(BlockchainAddress contractAddress, String payload) {
      this(contractAddress, payload, false);
    }

    public DecodedContract(BlockchainAddress contractAddress, String payload, Boolean isNewContract) {
      this.contractAddress = contractAddress;
      this.payload = payload;
      this.isNewContract = isNewContract;
    }
  }

  public static ContractData getAbi(String contractAddress) {
    String url = BlockchainUtils.BLOCKCHAIN_NODE_ENDPOINT + "/chain/contracts/" + contractAddress;

    String responseBody = null;
    String abi = null;
    String stateData = null;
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

      JsonNode stateNode = rootNode.path("serializedContract").path("state").path("data");
      stateData = stateNode.asText();

    } catch (Exception e) {
      e.printStackTrace();
    }
    return new ContractData(abi, stateData);
  }
}

