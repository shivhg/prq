package decodeEvents.tokenv2;

import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

import com.partisiablockchain.language.TokenV2;
import decodeEvents.BlockchainUtils;
import decodeEvents.DecodedTransactions;
import decodeEvents.TokenBulkTransferResponse;
import decodeEvents.TokenSingleTransferResponse;
import decodeEvents.TokenTransferFromResponse;

public class TokenV2ContractDecoder {
  private DecodedTransactions<TokenSingleTransferResponse> singleTransfer(BlockchainUtils.DecodedContract decodedContract) {
    TokenV2.TransferRpc deserialize = TokenV2.TransferRpc.
      deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));

    TokenSingleTransferResponse tokenSingleTransferResponse = new TokenSingleTransferResponse(deserialize.to().writeAsString(), deserialize.amount(), decodedContract.contractAddress().writeAsString());
    return new DecodedTransactions<>("singleTransfer", tokenSingleTransferResponse);
  }

  private DecodedTransactions<List<TokenSingleTransferResponse>> multiTransfer(BlockchainUtils.DecodedContract decodedContract) {
    TokenV2.BulkTransferRpc deserialize = TokenV2.BulkTransferRpc.
      deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));

    List<TokenSingleTransferResponse> tokenList = deserialize.transfers().stream().map(transfer -> new TokenSingleTransferResponse(transfer.to().writeAsString(), transfer.amount(), decodedContract.contractAddress().writeAsString())).collect(Collectors.toList());

    TokenBulkTransferResponse tokenBulkTransferResponse = new TokenBulkTransferResponse(tokenList);
    return new DecodedTransactions<>("multiTransfer", tokenList);
  }


  private DecodedTransactions<TokenTransferFromResponse> transferFrom(BlockchainUtils.DecodedContract decodedContract) {
    TokenV2.TransferFromRpc deserialize = TokenV2.TransferFromRpc.
      deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));

    TokenTransferFromResponse tokenTransferFromResponse = new TokenTransferFromResponse(deserialize.from().writeAsString(), deserialize.to().writeAsString(), deserialize.amount(), decodedContract.contractAddress().writeAsString());
    return new DecodedTransactions<>("transferFrom", tokenTransferFromResponse);
  }

  @SuppressWarnings("rawtypes")
  public DecodedTransactions decode(String payloadStr) {
    var decodedContract = BlockchainUtils.decodeEventPayload(payloadStr, false);
    return switch (decodedContract.payload().substring(0, 2)) {
      case "01" -> {
        DecodedTransactions<TokenSingleTransferResponse> decodedTransactions = singleTransfer(decodedContract);
        decodedTransactions.setContractType("MPC20V2");
        yield decodedTransactions;
      }
      case "03" -> {
        DecodedTransactions<TokenTransferFromResponse> decodedTransactions = transferFrom(decodedContract);
        decodedTransactions.setContractType("MPC20V2");
        yield decodedTransactions;
      }
      case "02" -> {
        DecodedTransactions<List<TokenSingleTransferResponse>> decodedTransactions = multiTransfer(decodedContract);
        decodedTransactions.setContractType("MPC20V2");
        yield decodedTransactions;
      }
      default -> new DecodedTransactions("Unknown");
    };
  }

  public TokenMintResponse getTokenDetailsDetails(String contractAddress) {
    var balanceMap = BlockchainUtils.getBalance(contractAddress);
    return new TokenMintResponse(balanceMap, contractAddress);
  }

  public TokenStateResponse getTokenState(String contractAddress) {
    var balanceMap = BlockchainUtils.getBalance(contractAddress);
    return new TokenStateResponse(balanceMap, contractAddress, "MPC20V2");
  }
}
