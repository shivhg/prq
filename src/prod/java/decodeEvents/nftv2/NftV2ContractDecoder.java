package decodeEvents.nftv2;

import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;

import com.partisiablockchain.dto.ContractState;
import com.partisiablockchain.language.NftV2Contract;
import com.partisiablockchain.language.abiclient.state.StateBytes;
import decodeEvents.BlockchainUtils;
import decodeEvents.DecodedTransactions;
import decodeEvents.NftBurnResponse;
import decodeEvents.NftTransferFromResponse;
import decodeEvents.NftV2MintResponse;

public class NftV2ContractDecoder {
  public DecodedTransactions<NftTransferFromResponse> transferNft(BlockchainUtils.DecodedContract decodedContract) {
    NftV2Contract.TransferFromRpc transferFromRpc = NftV2Contract.TransferFromRpc.deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));
    NftTransferFromResponse nftTransferFromResponse = new NftTransferFromResponse(transferFromRpc.from().toString(), transferFromRpc.to().writeAsString(), transferFromRpc.tokenId(), decodedContract.contractAddress().writeAsString());
    return new DecodedTransactions<>("transferNft", nftTransferFromResponse);
  }

  public DecodedTransactions<NftV2MintResponse> nftMint(BlockchainUtils.DecodedContract decodedContract) {
    NftV2Contract.MintRpc mintRpc = NftV2Contract.MintRpc.deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));
    NftV2MintResponse nftMintResponse = new NftV2MintResponse(mintRpc.to().writeAsString(), mintRpc.tokenId(), mintRpc.tokenUri(), decodedContract.contractAddress().writeAsString());
    return new DecodedTransactions<>("nftMint", nftMintResponse);
  }

  public DecodedTransactions<NftBurnResponse> nftBurn(BlockchainUtils.DecodedContract decodedContract) {
    NftV2Contract.BurnRpc burnRpc = NftV2Contract.BurnRpc.deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));
    NftBurnResponse nftBurnResponse = new NftBurnResponse(burnRpc.tokenId(), decodedContract.contractAddress().writeAsString());
    return new DecodedTransactions<>("nftBurn", nftBurnResponse);
  }

  @SuppressWarnings("rawtypes")
  public DecodedTransactions decode(String payloadStr) {
    var decodedContract = BlockchainUtils.decodeEventPayload(payloadStr, false);
    return switch (decodedContract.payload().substring(0, 2)) {
      case "03" -> {
        DecodedTransactions<NftTransferFromResponse> decodedTransactions = transferNft(decodedContract);
        decodedTransactions.setContractType("MPC721V1");
        yield decodedTransactions;
      }
      case "01" -> {
        DecodedTransactions<NftV2MintResponse> decodedTransactions = nftMint(decodedContract);
        decodedTransactions.setContractType("MPC721V1");
        yield decodedTransactions;
      }
      case "08" -> {
        DecodedTransactions<NftBurnResponse> decodedTransactions = nftBurn(decodedContract);
        decodedTransactions.setContractType("MPC721V1");
        yield decodedTransactions;
      }
      default -> new DecodedTransactions("Unknown");
    };
  }

  public TokenStateData getTokenState(String contractAddress) {
    var balanceMap = BlockchainUtils.getBalanceNft(contractAddress);
    return new TokenStateData(balanceMap, contractAddress, "MPC721V2");
  }

  public NftMintResponse getTokenDetailsDetails(String contractAddress) {
    var contractDetails = BlockchainUtils.getAbi(contractAddress);
    ContractState cs = BlockchainUtils.getGetContractstate(contractAddress);

    if (contractDetails.abi() == null || Objects.equals(contractDetails.abi(), "")) {
      throw new RuntimeException("Failed to get abi " + contractAddress);
    }

    NftV2Contract.NFTContractState tokenState = NftV2Contract.NFTContractState.deserialize(new StateBytes(Base64.getDecoder().decode(contractDetails.state())), cs);
    if (tokenState == null) {
      return null;
    }

    return new NftMintResponse(tokenState, "TokenMintUn");
  }
}

