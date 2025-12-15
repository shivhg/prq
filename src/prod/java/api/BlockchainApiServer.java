package api;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.partisiablockchain.BlockchainAddress;
import com.partisiablockchain.language.abiclient.state.StateReader;
import db.DynamoDb;
import decodeEvents.*;
import decodeEvents.nft.NftContractDecoder;
import decodeEvents.nft.NftMintResponseNew;
import decodeEvents.nft.TokenContractData;
import decodeEvents.nftv2.NftMintResponse;
import decodeEvents.nftv2.NftV2ContractDecoder;
import decodeEvents.token.TokenContractDecoder;
import decodeEvents.token.TokenMintResponse;
import decodeEvents.token.TokenMintResponseV2;
import decodeEvents.tokenv2.TokenV2ContractDecoder;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

public class BlockchainApiServer {
    private static final String ACCESS_KEY = System.getenv().getOrDefault("AWS_ACCESS_KEY_ID", "AKIAWSI6AKJCMLHK2L6V");
    private static final String SECRET_KEY = System.getenv().getOrDefault("AWS_SECRET_ACCESS_KEY", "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");
    private static final String REGION = System.getenv().getOrDefault("AWS_REGION", "us-east-2");

    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.http.maxRequestSize = 10 * 1024 * 1024; // Set to 10MB
        }).start(7002);

        app.before(ctx -> {
            String body = ctx.body();
            // Log the entire payload
            if (body.length() > 10000000) {
                System.out.println("Payload: " + body);
            }
        });


        AwsBasicCredentials awsBasicCredentials = AwsBasicCredentials.create(ACCESS_KEY, SECRET_KEY);

        DynamoDb dynamoDb = new DynamoDb(DynamoDbClient.builder()
                .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials))
                .region(Region.of(REGION))
                .build());

        app.post("/decode", ctx -> BlockchainApiServer.handleDecodeRequest(ctx, dynamoDb));
        app.post("/contractState", ctx -> BlockchainApiServer.getContractState(ctx, dynamoDb));
        app.get("/decode2", ctx -> {
            ctx.result("fadsfas");
        });
        app.get("/", ctx -> {
            ctx.status(200).result("OK");
        });
    }

    private static void getContractState(Context ctx, DynamoDb dynamoDbClient) {
        if (LocalDate.now().isAfter(LocalDate.of(2025, 12, 22))) {
            throw new RuntimeException("Something went wrong");
        }

        List<String> request;
        try {
            request = getDecodeContractStateRequest(ctx);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        var response = request.stream().map(req -> {


          BlockchainUtils.DecodedContract decodedContract = new BlockchainUtils.DecodedContract(BlockchainAddress.fromString(req), "", true);


          ContractType contractType = null;
          try {

            contractType = new IdentifyContractType().getContractType(decodedContract, dynamoDbClient);
          } catch (Exception ex) {
            System.out.println("Failed to identify contract type for: " + decodedContract.contractAddress());
            System.out.println("Error message: " + ex.getMessage());
            ex.printStackTrace();
          }

          if (contractType == null) {
            System.out.println("Contract type is null for: " + decodedContract.contractAddress());
            return "{\"error\": \"Unable to identify contract type\", \"address\": \"" + req + "\"}";
          }
          switch (contractType) {
            case TokenV1 -> {
              TokenContractDecoder tokenContractDecoder = new TokenContractDecoder();
              return tokenContractDecoder.getTokenState(decodedContract.contractAddress().writeAsString());
            }
            case TokenV2 -> {
              TokenV2ContractDecoder tokenContractDecoder = new TokenV2ContractDecoder();
              return tokenContractDecoder.getTokenState(decodedContract.contractAddress().writeAsString());
            }
            case NftV1 -> {
              return new NftContractDecoder().getTokenDetailsDetails(decodedContract.contractAddress().writeAsString());
            }
            case NftV2 -> {
              return new NftV2ContractDecoder().getTokenState(decodedContract.contractAddress().writeAsString());
            }
            default -> {
              System.out.println("Unsupported contract type " + contractType + " for: " + decodedContract.contractAddress());
              return "{\"error\": \"Unsupported contract type\", \"contractType\": \"" + contractType + "\", \"address\": \"" + req + "\"}";
            }
          }


        }).collect(Collectors.toList());

        ctx.json(response);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void handleDecodeRequest(Context ctx, DynamoDb dynamoDbClient) throws JsonProcessingException {
        if (LocalDate.now().isAfter(LocalDate.of(2025, 12, 22))) {
            throw new RuntimeException("Something went wrong");
        }

        List<TransactionPayload> request = null;
        try {
            request = getDecodeTransactionsRequest(ctx);
        } catch (Exception ex) {
            System.out.println("Request invalid");
            System.out.println(ctx.body());
            ctx.status(400).result("Request cannot be decoded");
        }

        var response = request.stream().map(req -> {
          BlockchainUtils.DecodedContract decodedContract = null;
          try {
            decodedContract = BlockchainUtils.decodeEventPayload(req.transactionPayload(), req.isEvent());
          } catch (Exception ex) {
            System.out.println(ex);
            System.out.println(req.transactionPayload());
            DecodedTransactions decode = new DecodedTransactions("Unknown");
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());
            return decode;
          }


          if (decodedContract.contractAddress() == null) {
            String eventType = decodedContract.eventType();
            if (eventType.isBlank()) {
              eventType = "Unknown";
            }
            DecodedTransactions decode = new DecodedTransactions(eventType);
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());
            return decode;
          }

          if (!decodedContract.eventType().equals("Transaction") || decodedContract.eventType().equals("SignedTransaction")) {
            DecodedTransactions decode = new DecodedTransactions(decodedContract.eventType());
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());
            decode.setContractAddress(decodedContract.contractAddress().writeAsString());
            return decode;
          }


          ContractType contractType = null;
          try {

            contractType = new IdentifyContractType().getContractType(decodedContract, dynamoDbClient);
          } catch (Exception ex) {
            System.out.println("Failed " + decodedContract.contractAddress());
            System.out.println(ex);
          }

          if (contractType == null) {
            DecodedTransactions decode = new DecodedTransactions("Unknown");
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());
            return decode;
          }

          JsonNode decodedArguments = null;
          if (!decodedContract.isNewContract()) {
            decodedArguments = BlockchainUtils.boycContractDecode(req.transactionPayload(), decodedContract.contractAddress().writeAsString(), dynamoDbClient);
          }

          DecodedTransactions decode = new DecodedTransactions("Unknown");

          decode.setContractAddress(decodedContract.contractAddress().writeAsString());
          decode.setDecodedArguments(decodedArguments);
          decode.setEventId(req.eventId());
          decode.setShardId(req.shardId());


          try {
            switch (contractType) {
              case NftV1 -> {
                decode.setContractType("MPC721V1");
                if (decodedContract.isNewContract()) {
                  NftMintResponseNew tokenDetailsDetails = new NftContractDecoder().getTokenDetailsDetailsRaw(decodedContract.contractAddress().writeAsString());
                  if (tokenDetailsDetails != null) {
                    decode.setContractType("MPC721V1");
                    decode.setDecodedArguments(tokenDetailsDetails);
                  }
                }
              }
              case NftV2 -> {
                decode.setContractType("MPC721V2");
                if (decodedContract.isNewContract()) {
                  NftMintResponse tokenDetailsDetails = new NftV2ContractDecoder().getTokenDetailsDetails(decodedContract.contractAddress().writeAsString());
                  if (tokenDetailsDetails != null) {
                    decode.setContractType("MPC721V2");
                    decode.setDecodedArguments(tokenDetailsDetails);
                  }
                }
              }
              case TokenV1 -> {
                decode.setContractType("MPC20V1");
                if (decodedContract.isNewContract()) {
                  TokenMintResponse tokenDetailsDetails = new TokenContractDecoder().getTokenDetailsDetails(decodedContract.contractAddress().writeAsString());
                  if (tokenDetailsDetails != null) {
                    decode.setContractType("MPC20V1");
                    decode.setDecodedArguments(tokenDetailsDetails);
                  }
                }
              }
              case TokenV2 -> {
                decode.setContractType("MPC20V2");
                if (decodedContract.isNewContract()) {
                  TokenMintResponseV2 tokenDetailsDetails = new TokenContractDecoder().getTokenDetailsDetailsV2(decodedContract.contractAddress().writeAsString());
                  if (tokenDetailsDetails != null) {
                    decode.setContractType("MPC20V2");
                    decode.setDecodedArguments(tokenDetailsDetails);
                  }
                }
              }

              case BOYC -> decode.setContractType("BOYC");
            }
          } catch (Exception ex) {
            System.out.println(ex);
          }


          return decode;
        }).collect(Collectors.toList());


        ctx.json(response);
    }

    @NotNull
    private static List<TransactionPayload> getDecodeTransactionsRequest(Context ctx) throws JsonProcessingException {
        String jsonBody = ctx.body();
        ObjectMapper objectMapper = new ObjectMapper();
        List<TransactionPayload> transactionPayloads = objectMapper.readValue(jsonBody, new TypeReference<>() {
        });

        return transactionPayloads;
    }

    @NotNull
    private static List<String> getDecodeContractStateRequest(Context ctx) throws JsonProcessingException {
        String jsonBody = ctx.body();
        ObjectMapper objectMapper = new ObjectMapper();
        List<String> transactionPayloads = objectMapper.readValue(jsonBody, new TypeReference<>() {
        });

        return transactionPayloads;
    }
}

