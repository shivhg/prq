package api;

import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.partisiablockchain.BlockchainAddress;
import db.DynamoDb;
import decodeEvents.BlockchainUtils;
import decodeEvents.ContractType;
import decodeEvents.DecodedTransactions;
import decodeEvents.IdentifyContractType;
import decodeEvents.nft.NftContractDecoder;
import decodeEvents.nftv2.NftV2ContractDecoder;
import decodeEvents.token.TokenContractDecoder;
import decodeEvents.token.TokenMintResponse;
import decodeEvents.tokenv2.TokenV2ContractDecoder;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

public class BlockchainApiServer {
  private static final String ACCESS_KEY = "AKIAXB43CIDHMW3AEGKW"; // Placeholder, replace with actual access key
  private static final String SECRET_KEY = "3viFZ8cpezVMoC/DpX2dxWGdsqTy6uzEYsTs5Yek"; // Placeholder, replace with actual secret key
  private static final String REGION = "us-east-1";

  public static void main(String[] args) {
    Javalin app = Javalin.create(config -> {
      config.http.maxRequestSize = 10 * 1024 * 1024; // Set to 10MB
    }).start(7000);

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
    List<String> request;
    try {
      request = getDecodeContractStateRequest(ctx);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }

    var response = request.stream().map(req -> {


      BlockchainUtils.DecodedContract decodedContract = new BlockchainUtils.DecodedContract(BlockchainAddress.fromString(req), "", true);
      ContractType contractType = new IdentifyContractType().getContractType(decodedContract, dynamoDbClient);
      if (contractType == null) {
        return "";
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
          return "";
        }
      }


    }).collect(Collectors.toList());

    ctx.json(response);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static void handleDecodeRequest(Context ctx, DynamoDb dynamoDbClient) throws JsonProcessingException {
    List<TransactionPayload> request = null;
    try {
      request = getDecodeTransactionsRequest(ctx);
    } catch (Exception ex) {
      System.out.println("Request invalid");
      System.out.println(ctx.body());
      ctx.status(400).result("Request cannot be decoded");
    }

    var response = request.stream().map(req -> {
      if (req.isEvent()) {
        BlockchainUtils.DecodedContract decodedContract = null;
        try {
          decodedContract = BlockchainUtils.decodeEventPayload(req.transactionPayload());
        } catch (Exception ex) {
          System.out.println(ex);
          System.out.println(req.transactionPayload());
        }
        if (decodedContract.contractAddress() == null) {
          DecodedTransactions decode = new DecodedTransactions("Unknown");
          decode.setEventId(req.eventId());
          decode.setShardId(req.shardId());
          return decode;
        }


        ContractType contractType = new IdentifyContractType().getContractType(decodedContract, dynamoDbClient);
        if (contractType == null) {
          DecodedTransactions decode = new DecodedTransactions("Unknown");
          decode.setEventId(req.eventId());
          decode.setShardId(req.shardId());
          return decode;
        }
        switch (contractType) {
          case TokenV1 -> {
            TokenContractDecoder tokenContractDecoder = new TokenContractDecoder();
            DecodedTransactions decode = tokenContractDecoder.decode(req.transactionPayload());
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());
            if (decodedContract.isNewContract()) {
              TokenMintResponse tokenDetailsDetails = tokenContractDecoder.getTokenDetailsDetails(decodedContract.contractAddress().writeAsString());
              if (tokenDetailsDetails == null) {
                decode.setEventType("Unknown");
                return decode;
              }
              decode.setEventType("Mint");
              decode.setContractType("MPC20V1");

              decode.setDecodedArguments(tokenDetailsDetails);
            }
            return decode;
          }
          case NftV1 -> {
            DecodedTransactions decode = new NftContractDecoder().decode(req.transactionPayload());
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());
            return decode;
          }
          case TokenV2 -> {
            TokenV2ContractDecoder tokenV2ContractDecoder = new TokenV2ContractDecoder();
            DecodedTransactions decode = tokenV2ContractDecoder.decode(req.transactionPayload());
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());

            if (decodedContract.isNewContract()) {
              TokenMintResponse tokenDetailsDetails = new TokenContractDecoder().getTokenDetailsDetails(decodedContract.contractAddress().writeAsString());
              if (tokenDetailsDetails == null) {
                decode.setEventType("Unknown");
                return decode;
              }

              decode.setEventType("Mint");
              decode.setContractType("MPC20V2");

              decode.setDecodedArguments(tokenDetailsDetails);
            }
            return decode;
          }
          case NftV2 -> {
            DecodedTransactions decode = new NftV2ContractDecoder().decode(req.transactionPayload());
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());
            return decode;
          }
          default -> {
            DecodedTransactions decode = new DecodedTransactions("Unknown");
            decode.setEventId(req.eventId());
            decode.setShardId(req.shardId());
            return decode;
          }
        }
      }

      return null;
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

