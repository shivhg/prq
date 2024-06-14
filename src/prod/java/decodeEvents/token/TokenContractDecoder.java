package decodeEvents.token;

import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.partisiablockchain.dto.ContractState;
import com.partisiablockchain.language.TokenContract;
import com.partisiablockchain.language.TokenV2;
import com.partisiablockchain.language.abiclient.state.StateBytes;
import com.secata.tools.coverage.ExceptionConverter;
import decodeEvents.BlockchainUtils;
import decodeEvents.DecodedTransactions;
import decodeEvents.TokenSingleTransferResponse;
import decodeEvents.TokenTransferFromResponse;

public class TokenContractDecoder {
  private DecodedTransactions<TokenSingleTransferResponse> singleTransfer(BlockchainUtils.DecodedContract decodedContract) {
    TokenContract.TransferRpc deserialize = TokenContract.TransferRpc.
      deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));

    TokenSingleTransferResponse tokenSingleTransferResponse = new TokenSingleTransferResponse(deserialize.to().writeAsString(), deserialize.amount(), decodedContract.contractAddress().writeAsString());
    return new DecodedTransactions<>("singleTransfer", tokenSingleTransferResponse);
  }

  private DecodedTransactions<List<TokenSingleTransferResponse>> multiTransfer(BlockchainUtils.DecodedContract decodedContract) {
    TokenContract.BulkTransferRpc deserialize = TokenContract.BulkTransferRpc.
      deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));

    List<TokenSingleTransferResponse> tokenList = deserialize.transfers().stream().map(transfer -> new TokenSingleTransferResponse(transfer.to().writeAsString(), transfer.amount(), decodedContract.contractAddress().writeAsString())).collect(Collectors.toList());

    return new DecodedTransactions<>("multiTransfer", tokenList);
  }


  private DecodedTransactions<TokenTransferFromResponse> transferFrom(BlockchainUtils.DecodedContract decodedContract) {
    TokenContract.TransferFromRpc deserialize = TokenContract.TransferFromRpc.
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
        decodedTransactions.setContractType("MPC20V1");
        yield decodedTransactions;
      }
      case "03" -> {
        DecodedTransactions<TokenTransferFromResponse> decodedTransactions = transferFrom(decodedContract);
        decodedTransactions.setContractType("MPC20V1");
        yield decodedTransactions;
      }
      case "02" -> {
        DecodedTransactions<List<TokenSingleTransferResponse>> decodedTransactions = multiTransfer(decodedContract);
        decodedTransactions.setContractType("MPC20V1");
        yield decodedTransactions;
      }
      default -> new DecodedTransactions("Unknown");
    };
  }

  public TokenMintResponse getTokenDetailsDetails(String contractAddress) {
    ContractState cs = BlockchainUtils.getGetContractstate(contractAddress);
    var contractDetails = BlockchainUtils.getAbi(contractAddress);
    if (contractDetails.abi() == null || Objects.equals(contractDetails.abi(), "")) {
      throw new RuntimeException("Failed to get abi " + contractAddress);
    }

    TokenContract.TokenState tokenState = TokenContract.TokenState.deserialize(new StateBytes(Base64.getDecoder().decode(contractDetails.state())), cs);
    if (tokenState == null) {
      return null;
    }

    return new TokenMintResponse(tokenState, "TokenMintUn");
  }

  public TokenMintResponseV2 getTokenDetailsDetailsV2(String contractAddress) {
    ContractState cs = BlockchainUtils.getGetContractstate(contractAddress);
    var contractDetails = BlockchainUtils.getAbi(contractAddress);
    if (contractDetails.abi() == null || Objects.equals(contractDetails.abi(), "")) {
      throw new RuntimeException("Failed to get abi " + contractAddress);
    }

    TokenV2.TokenState tokenState = TokenV2.TokenState.deserialize(new StateBytes(Base64.getDecoder().decode(contractDetails.state())), cs);
    if (tokenState == null) {
      return null;
    }

    return new TokenMintResponseV2(tokenState, "TokenMintUn");
  }

  public TokenStateResponse getTokenState(String contractAddress) {
    return new TokenStateResponse(BlockchainUtils.gotTokenV1Balance(contractAddress), contractAddress, "MPC20V1");
  }
}

