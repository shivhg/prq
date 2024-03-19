package decodeEvents;

import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.partisiablockchain.BlockchainAddress;
import com.partisiablockchain.client.BlockchainClient;
import com.partisiablockchain.language.TransactionAndEventDeserializationGenerated;
import com.partisiablockchain.language.abiclient.state.StateReader;
import com.partisiablockchain.language.abimodel.model.TypeSpec;
import com.secata.stream.SafeDataInputStream;
import com.secata.stream.SafeDataOutputStream;

public class BlockchainUtils {
  static final String BLOCKCHAIN_NODE_ENDPOINT = "http://34.145.182.185:8080";
  static final String TESTNET_NODE_ENDPOINT = "https://node1.testnet.partisiablockchain.com";

  public static DecodedContract decodeEventPayload(String payloadStr) {
    var payload = Base64.getDecoder().decode(payloadStr);
    var event = TransactionAndEventDeserializationGenerated.ExecutableEvent.deserialize(payload);
    if (!(event.eventTransaction().innerEvent().getClass().getSimpleName().equals("Transaction"))) {
      return new DecodedContract(null, "");
    }

    TransactionAndEventDeserializationGenerated.Transaction.InteractContract interact = null;
    var transaction = (TransactionAndEventDeserializationGenerated.InnerEvent.Transaction) event.eventTransaction().innerEvent();
    if (transaction.innerTransaction().transaction().getClass().getSimpleName().equals("DeployContract")) {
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


  public static Map<String, BigInteger> getBalance(String contractAddressStr) {
    String NodeEndpoint = BLOCKCHAIN_NODE_ENDPOINT;
    BlockchainAddress contractAddress = BlockchainAddress.fromString(contractAddressStr);

    return getBalances(NodeEndpoint, contractAddress);
  }

  public static List<Map.Entry<BlockchainAddress, BigInteger>> readTenBalances(
    BlockchainClient blockchainClient, int balancesTreeId, BlockchainAddress start, BlockchainAddress contractAddress) {
    byte[] startBytes = start == null ? null : SafeDataOutputStream.serialize(start::write);
    List<Map.Entry<byte[], byte[]>> nextN =
      blockchainClient.getContractStateAvlNextN(contractAddress, balancesTreeId, startBytes, 100);


    return nextN.stream()
      .map(
        entry ->
          Map.entry(
            SafeDataInputStream.readFully(entry.getKey(), BlockchainAddress::read),
            new StateReader(entry.getValue(), null)
              .readSimpleType(TypeSpec.TypeIndex.u128)
              .u128Value()))
      .toList();
  }

  private static Map<String, BigInteger> getBalances(String NodeEndpoint, BlockchainAddress contractAddress) {
    final BlockchainClient blockchainClient =
      BlockchainClient.create(NodeEndpoint, 3);
    Map<String, BigInteger> balancesMap = new HashMap<>();


    // It is also possible to query multiple avl entries at once using the getNextN endpoint
    // Using this it is possible to iterate through all entries
    System.out.println("\nFirst 100 balances:");
    BlockchainAddress lastKey = null;
    for (int i = 0; i < 10; i++) {
      List<Map.Entry<BlockchainAddress, BigInteger>> entries =
        readTenBalances(blockchainClient, 0, lastKey, contractAddress);
      for (Map.Entry<BlockchainAddress, BigInteger> entry : entries) {
        balancesMap.put(entry.getKey().toString(), entry.getValue());
      }

      if (entries.size() < 100) {
        break;
      }
      lastKey = entries.get(entries.size() - 1).getKey();
    }

    return balancesMap;
  }

  public static Map<String, BlockchainAddress> getBalanceNft(String contractAddressStr) {
    String NodeEndpoint = BLOCKCHAIN_NODE_ENDPOINT;
    BlockchainAddress contractAddress = BlockchainAddress.fromString(contractAddressStr);

    return getBalancesNft(NodeEndpoint, contractAddress);
  }

  private static Map<String, BlockchainAddress> getBalancesNft(String NodeEndpoint, BlockchainAddress contractAddress) {
    final BlockchainClient blockchainClient =
      BlockchainClient.create(NodeEndpoint, 3);
    Map<String, BlockchainAddress> balancesMap = new HashMap<>();


    // It is also possible to query multiple avl entries at once using the getNextN endpoint
    // Using this it is possible to iterate through all entries
    System.out.println("\nFirst 100 balances:");
    String lastKey = null;
    for (int i = 0; i < 10; i++) {
      List<Map.Entry<String, BlockchainAddress>> entries =
        readTenBalancesNft(blockchainClient, 0, lastKey, contractAddress);
      for (Map.Entry<String, BlockchainAddress> entry : entries) {
        balancesMap.put(entry.getKey().toString(), entry.getValue());
      }

      if (entries.size() < 100) {
        break;
      }
      lastKey = entries.get(entries.size() - 1).getKey();
    }

    return balancesMap;
  }

  public static List<Map.Entry<String, BlockchainAddress>> readTenBalancesNft(
    BlockchainClient blockchainClient, int balancesTreeId, String start, BlockchainAddress contractAddress) {
    byte[] startBytes = start == null ? null : start.getBytes();
    List<Map.Entry<byte[], byte[]>> nextN =
      blockchainClient.getContractStateAvlNextN(contractAddress, balancesTreeId, startBytes, 100);


    return nextN.stream()
      .map(
        entry ->
          Map.entry(
            base64ToHex(entry.getKey()),
            SafeDataInputStream.readFully(entry.getValue(), BlockchainAddress::read)
          ))
      .toList();
  }


  public static String base64ToHex(byte[] decodedBytes) {
    // Convert decoded bytes to a decimal string
    int i = decodedBytes.length - 1;
    // Find the position of the last non-zero byte
    while (i >= 0 && decodedBytes[i] == 0) {
      --i;
    }

    // If all bytes are zeros, return "0"
    if (i == -1) return "0";

    // Copy only the relevant part of the byte array
    byte[] trimmedBytes = Arrays.copyOf(decodedBytes, i + 1);

    // Convert the trimmed byte array to a decimal string using BigInteger
    BigInteger number = new BigInteger(1, trimmedBytes);
    return number.toString();
  }

}

