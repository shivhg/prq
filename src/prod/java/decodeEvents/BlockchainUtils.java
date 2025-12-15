package decodeEvents;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.partisiablockchain.BlockchainAddress;
import com.partisiablockchain.client.BlockchainClient;
import com.partisiablockchain.dto.ContractState;
import com.partisiablockchain.language.TransactionAndEventDeserializationGenerated;
import com.partisiablockchain.language.abiclient.rpc.RpcReadException;
import com.partisiablockchain.language.abiclient.rpc.RpcReader;
import com.partisiablockchain.language.abiclient.rpc.RpcValue;
import com.partisiablockchain.language.abiclient.state.StateReader;
import com.partisiablockchain.language.abiclient.value.JsonRpcConverter;
import com.partisiablockchain.language.abiclient.value.ScValue;
import com.partisiablockchain.language.abiclient.value.ScValueStruct;
import com.partisiablockchain.language.abimodel.model.*;
import com.partisiablockchain.language.abimodel.parser.AbiParser;
import com.secata.stream.SafeDataInputStream;
import com.secata.stream.SafeDataOutputStream;
import com.secata.tools.coverage.ExceptionConverter;
import db.DynamoDb;

import static java.util.Objects.requireNonNull;

public class BlockchainUtils {
//    static final String BLOCKCHAIN_NODE_ENDPOINT_MAINNET = "http://pbc-reader-service.prod.svc.cluster.local:8080";
//    static final String BLOCKCHAIN_NODE_ENDPOINT_TESTNET = "http://164.52.222.76:8080";
    static final String BLOCKCHAIN_NODE_ENDPOINT_TESTNET = System.getenv().getOrDefault("BLOCKCHAIN_NODE_ENDPOINT_TESTNET", "http://164.52.222.76:8080");
    static final String BLOCKCHAIN_NODE_ENDPOINT = BLOCKCHAIN_NODE_ENDPOINT_TESTNET;

    public static DecodedContract decodeEventPayload(String payloadStr, boolean isEvent) {
        var payload = Base64.getDecoder().decode(payloadStr);
        if (!isEvent) {
            var tran = TransactionAndEventDeserializationGenerated.SignedTransaction.deserialize(payload);
            tran.innerPart().transaction().contractId();
            System.out.println(tran.innerPart().transaction().contractId());
            return new DecodedContract(tran.innerPart().transaction().contractId(), "", false, "SignedTransaction");
        }
        var event = TransactionAndEventDeserializationGenerated.ExecutableEvent.deserialize(payload);
        TransactionAndEventDeserializationGenerated.InnerEvent innerEvent = event.eventTransaction().innerEvent();
        String eventType = innerEvent.getClass().getSimpleName();


        if (!(eventType.equals("Transaction"))) {
            if (eventType.equals("Callback")) {
                var addr = ((TransactionAndEventDeserializationGenerated.InnerEvent.Callback) innerEvent).callbackToContract().address();
                return new DecodedContract(addr, "", false, "Contract callback");
            }
            TransactionAndEventDeserializationGenerated.InnerSystemEvent innerSystemEvent = ((TransactionAndEventDeserializationGenerated.InnerEvent.System) innerEvent).innerSystemEvent();

            String systemEventType = innerSystemEvent.getClass().getSimpleName();

            BlockchainAddress addr = null;
            if (systemEventType.equals("UpdateLocalPluginState")) {
                addr = ((TransactionAndEventDeserializationGenerated.InnerSystemEvent.UpdateLocalPluginState) innerSystemEvent).updateLocalPluginStateEvent().update().context();
            } else if (systemEventType.equals("Callback")) {
                systemEventType = "Callback response";
                addr = ((TransactionAndEventDeserializationGenerated.InnerSystemEvent.Callback) innerSystemEvent).callbackEvent().returnEnvelope().contract();
            }

            return new DecodedContract(addr, "", false, systemEventType);
        }

        TransactionAndEventDeserializationGenerated.Transaction.InteractContract interact = null;
        var transaction = (TransactionAndEventDeserializationGenerated.InnerEvent.Transaction) innerEvent;
        String simpleName = transaction.innerTransaction().transaction().getClass().getSimpleName();
        if (simpleName.equals("DeployContract")) {
            var interact2 = (TransactionAndEventDeserializationGenerated.Transaction.DeployContract) transaction.innerTransaction().transaction();
            TransactionAndEventDeserializationGenerated.CreateContractTransaction contractTransaction = interact2.createContractTransaction();
            var contractAddress = contractTransaction.address();

            return new DecodedContract(contractAddress, Base64.getEncoder().encodeToString(contractTransaction.abi()), true, eventType);
        }

        interact = (TransactionAndEventDeserializationGenerated.Transaction.InteractContract)
                transaction.innerTransaction().transaction();
        TransactionAndEventDeserializationGenerated.InteractWithContractTransaction
                interactWithContractTransaction = interact.interactWithContractTransaction();
        var rpcPayload = interactWithContractTransaction.payload();
        String formattedPayload = HexFormat.of().formatHex(rpcPayload);
        return new DecodedContract(interactWithContractTransaction.contractId(), formattedPayload, false, eventType);
    }

    public static byte[] decodeEventPayloadByte(String payloadStr) {
        var payload = Base64.getDecoder().decode(payloadStr);
        var event = TransactionAndEventDeserializationGenerated.ExecutableEvent.deserialize(payload);
        if (!(event.eventTransaction().innerEvent().getClass().getSimpleName().equals("Transaction"))) {
            return null;
        }

        TransactionAndEventDeserializationGenerated.Transaction.InteractContract interact = null;
        var transaction = (TransactionAndEventDeserializationGenerated.InnerEvent.Transaction) event.eventTransaction().innerEvent();
        if (transaction.innerTransaction().transaction().getClass().getSimpleName().equals("DeployContract")) {
            var interact2 = (TransactionAndEventDeserializationGenerated.Transaction.DeployContract) transaction.innerTransaction().transaction();
            TransactionAndEventDeserializationGenerated.CreateContractTransaction contractTransaction = interact2.createContractTransaction();
            var contractAddress = contractTransaction.address();

            return null;
        }

        interact = (TransactionAndEventDeserializationGenerated.Transaction.InteractContract)
                transaction.innerTransaction().transaction();
        TransactionAndEventDeserializationGenerated.InteractWithContractTransaction
                interactWithContractTransaction = interact.interactWithContractTransaction();
        var rpcPayload = interactWithContractTransaction.payload();
        return rpcPayload;
    }

    public static DecodedContract decodeTransactionPayload(String payloadStr) {
        var payload = Base64.getDecoder().decode(payloadStr);
        var transaction = TransactionAndEventDeserializationGenerated.SignedTransaction.deserialize(payload);
        var txInner = transaction.innerPart();

        String formattedPayload = HexFormat.of().formatHex(txInner.transaction().payload());
        return new DecodedContract(txInner.transaction().contractId(), formattedPayload);
    }

    public record DecodedContract(BlockchainAddress contractAddress, String payload, Boolean isNewContract, String eventType) {
        public DecodedContract(BlockchainAddress contractAddress, String payload) {
            this(contractAddress, payload, false);
        }

        public DecodedContract(BlockchainAddress contractAddress, String payload, Boolean isNewContract) {
            this(contractAddress, payload, isNewContract, "");
        }

        public DecodedContract(BlockchainAddress contractAddress, String payload, Boolean isNewContract, String eventType) {
            this.contractAddress = contractAddress;
            this.payload = payload;
            this.isNewContract = isNewContract;
            this.eventType = eventType;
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
        try {
            byte[] startBytes = start == null ? null : SafeDataOutputStream.serialize(start::write);
            List<Map.Entry<byte[], byte[]>> nextN =
                    blockchainClient.getContractStateAvlNextN(contractAddress, balancesTreeId, startBytes, 100);


            return nextN.stream()
                    .map(
                            entry ->
                                    Map.entry(
                                            SafeDataInputStream.readFully(entry.getKey(), BlockchainAddress::read),
                                            StateReader.create(entry.getValue(), null, null)
                                                    .readSimpleType(TypeSpec.TypeIndex.u128)
                                                    .u128Value()))
                    .toList();
        } catch (Exception e) {
            System.err.println("Failed to read balances (Jersey deserialization issue): " + e.getMessage());
            // Return empty list as fallback - contract identification still works
            return List.of();
        }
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
                balancesMap.put(entry.getKey().writeAsString(), entry.getValue());
            }

            if (entries.size() < 100) {
                break;
            }
            lastKey = entries.get(entries.size() - 1).getKey();
        }

        return balancesMap;
    }

    public static Map<String, String> getBalanceNft(String contractAddressStr) {
        String NodeEndpoint = BLOCKCHAIN_NODE_ENDPOINT;
        BlockchainAddress contractAddress = BlockchainAddress.fromString(contractAddressStr);

        return getBalancesNft(NodeEndpoint, contractAddress);
    }

    private static Map<String, String> getBalancesNft(String NodeEndpoint, BlockchainAddress contractAddress) {
        final BlockchainClient blockchainClient =
                BlockchainClient.create(NodeEndpoint, 3);
        Map<String, String> balancesMap = new HashMap<>();


        // It is also possible to query multiple avl entries at once using the getNextN endpoint
        // Using this it is possible to iterate through all entries
        System.out.println("\nFirst 100 balances:");
        String lastKey = null;
        for (int i = 0; i < 10; i++) {
            List<Map.Entry<String, BlockchainAddress>> entries =
                    readTenBalancesNft(blockchainClient, 0, lastKey, contractAddress);
            for (Map.Entry<String, BlockchainAddress> entry : entries) {
                balancesMap.put(entry.getKey().toString(), entry.getValue().writeAsString());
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

    public static Map<String, BigInteger> gotTokenV1Balance(String contractAddress) {
        final BlockchainClient blockchainClient =
                BlockchainClient.create(BLOCKCHAIN_NODE_ENDPOINT, 3);

        Map<String, BigInteger> bal = new HashMap<>();
        ContractState contractState =
                blockchainClient.getContractState(BlockchainAddress.fromString(contractAddress), BlockchainClient.StateOutput.BINARY);
        byte[] stateBytes =
                ExceptionConverter.call(() -> contractState.serializedContract().binaryValue());


        ScValueStruct scValueStruct =
                StateReader.create(stateBytes, new AbiParser(contractState.abi()).parseAbi().contract())
                        .readState();
        LinkedHashMap<ScValue, ScValue> balancesTreeId = scValueStruct.getFieldValue("balances").mapValue().map();

        for (Map.Entry<ScValue, ScValue> entry : balancesTreeId.entrySet()) {
            BlockchainAddress x = SafeDataInputStream.readFully(entry.getKey().addressValue().bytes(), BlockchainAddress::read);
            bal.put(x.writeAsString(), entry.getValue().u128Value());
        }

        return bal;
    }

    public static ContractState getGetContractstate(String contractAddress) {
        final BlockchainClient blockchainClient =
          BlockchainClient.create(BLOCKCHAIN_NODE_ENDPOINT, 3);

        ContractState contractState =
          blockchainClient.getContractState(BlockchainAddress.fromString(contractAddress), BlockchainClient.StateOutput.BINARY);
        return contractState;
    }

    public static ScValueStruct gotTokenV1BalanceAll(String contractAddress) {
        final BlockchainClient blockchainClient =
                BlockchainClient.create(BLOCKCHAIN_NODE_ENDPOINT, 3);
        ContractState contractState =
                blockchainClient.getContractState(BlockchainAddress.fromString(contractAddress), BlockchainClient.StateOutput.BINARY);
        byte[] stateBytes =
                ExceptionConverter.call(() -> contractState.serializedContract().binaryValue());


        byte[] abi = contractState.abi();
        AbiParser abiParser = new AbiParser(abi);
        FileAbi fileAbi = abiParser.parseAbi();
        StateReader stateReader = StateReader.create(stateBytes, fileAbi.contract());
        ScValueStruct state = stateReader.readState();
        System.out.println(state.getFieldValue("name"));
        System.out.println(state.getFieldValue("decimals").u32Value());
        System.out.println(state.getFieldValue("symbol"));

        return state;
    }

    public static JsonNode boycContractDecode(String payloadStr, String contractAddress, DynamoDb dynamoDbClient) {
//        String abiStr = "UEJDQUJJCQAABQEAAAAABAEAAAAWQnlvY1Rva2VuQ29udHJhY3RTdGF0ZQAAAAMAAAAHYWxsb3dlZBIPEg0SAAEAAAAKYnlvY1N5bWJvbBILAAAAEHBlbmRpbmdUcmFuc2ZlcnMSDxITEgADAQAAAApBbGxvd2FuY2VzAAAAAQAAAAphbGxvd2FuY2VzEg8SDRIAAgEAAAASTm9uWmVyb1Vuc2lnbmVkMTI4AAAAAQAAAAV2YWx1ZRIYAQAAAA9QZW5kaW5nVHJhbnNmZXIAAAAEAAAABmFtb3VudBIAAgAAAAhyZWNlaXZlchINAAAABnNlbmRlchINAAAAB3NwZW5kZXISDQAAAAYBAAAABmNyZWF0Zf////8PAAAAAQAAAAZzeW1ib2wLAgAAAAh0cmFuc2ZlcgEAAAACAAAACHJlY2VpdmVyDQAAAAZhbW91bnQFAgAAAAx0cmFuc2ZlckZyb20DAAAAAwAAAAZzZW5kZXINAAAACHJlY2VpdmVyDQAAAAZhbW91bnQFAgAAAAdhcHByb3ZlBQAAAAIAAAAHc3BlbmRlcg0AAAAGYW1vdW50BQIAAAAFYWJvcnQGAAAAAQAAAA90cmFuc2FjdGlvbkhhc2gTAwAAABB0cmFuc2ZlckNhbGxiYWNrAQAAAAEAAAAPdHJhbnNhY3Rpb25IYXNoEwAA";
//        byte[] abi2 = Base64.getDecoder().decode(abiStr);


      byte[] abi;
      var abiStr = dynamoDbClient.getContractType(contractAddress + "_ABI");
      if (abiStr != null && !abiStr.isEmpty()) {
        abi = Base64.getDecoder().decode(abiStr);
      } else {
        final BlockchainClient blockchainClient =
          BlockchainClient.create(BLOCKCHAIN_NODE_ENDPOINT, 3);
        try {
          abi = blockchainClient.getContractState(BlockchainAddress.fromString(contractAddress)).abi();
        } catch (Exception ex) {
          System.out.println("payloadStr-- " + payloadStr + " -- " + contractAddress);
          if (!Objects.equals(ex.toString(), "jakarta.ws.rs.NotFoundException: HTTP 404 Not Found")) {
            throw ex;
          }
          return null;
        }

        dynamoDbClient.putContractType(contractAddress + "_ABI", Base64.getEncoder().encodeToString(abi));
      }


      FileAbi fileAbi = new AbiParser(abi).parseAbi();
      var txPayload = decodeEventPayloadByte(payloadStr);

      RpcValue rpcValue = null;
      try {
        rpcValue = RpcReader.create(txPayload, fileAbi, TransactionKind.Action).readRpc();
      } catch (RpcReadException ex) {
        System.out.println("Failed to decoded for " + txPayload + " contract " + contractAddress);
        return null;
      } catch (Exception ex) {
          System.out.println("Generic exception - Failed to decoded for " + txPayload + " contract " + contractAddress);
          return null;
      }

      String name = rpcValue.contractInvocation().name();
//        if (Objects.equals(name, "transfer")) {
//            BlockchainAddress x = SafeDataInputStream.readFully(rpcValue.arguments().get(0).addressValue().bytes(), BlockchainAddress::read);
//            BigInteger x1 = rpcValue.arguments().get(1).u128Value();
//            TokenSingleTransferResponse tokenSingleTransferResponse = new TokenSingleTransferResponse(x.writeAsString(), x1, s);
//
//            return tokenSingleTransferResponse;
//        }


      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode values = JsonRpcConverter.toJson(rpcValue);
      String jsonString = null;
      try {
        jsonString = objectMapper.writeValueAsString(values);
        System.out.println(jsonString);
      } catch (IOException e) {
        e.printStackTrace();
      }


      return values;
    }

    public static Map<BigInteger, String> getNftV1Balance(String contractAddress) {
        BlockchainClient blockchainClient = BlockchainClient.create(BLOCKCHAIN_NODE_ENDPOINT, 3);
        Map<BigInteger, String> bal = new HashMap<>();
        ContractState contractState =
                blockchainClient.getContractState(BlockchainAddress.fromString(contractAddress), BlockchainClient.StateOutput.BINARY);
        byte[] stateBytes =
                ExceptionConverter.call(() -> contractState.serializedContract().binaryValue());


        ScValueStruct scValueStruct =
                StateReader.create(stateBytes, new AbiParser(contractState.abi()).parseAbi().contract())
                        .readState();
        LinkedHashMap<ScValue, ScValue> balancesTreeId = scValueStruct.getFieldValue("owners").mapValue().map();

        for (Map.Entry<ScValue, ScValue> entry : balancesTreeId.entrySet()) {
            BlockchainAddress x = SafeDataInputStream.readFully(entry.getValue().addressValue().bytes(), BlockchainAddress::read);
            bal.put(entry.getKey().u128Value(), x.writeAsString());
        }

        return bal;
    }

}

