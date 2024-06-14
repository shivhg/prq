package decodeEvents.nft;

import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;

import com.partisiablockchain.dto.ContractState;
import com.partisiablockchain.language.NftContract;
import com.partisiablockchain.language.abiclient.state.StateBytes;
import decodeEvents.BlockchainUtils;
import decodeEvents.DecodedTransactions;
import decodeEvents.NftBurnResponse;
import decodeEvents.NftMintResponse;
import decodeEvents.NftTransferFromResponse;

public class NftContractDecoder {
  public DecodedTransactions<NftTransferFromResponse> transferNft(BlockchainUtils.DecodedContract decodedContract) {
    NftContract.TransferFromRpc transferFromRpc = NftContract.TransferFromRpc.deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));
    NftTransferFromResponse nftTransferFromResponse = new NftTransferFromResponse(transferFromRpc.from().toString(), transferFromRpc.to().writeAsString(), transferFromRpc.tokenId(), decodedContract.contractAddress().writeAsString());
    return new DecodedTransactions<>("transferNft", nftTransferFromResponse);
  }

  public DecodedTransactions<NftMintResponse> nftMint(BlockchainUtils.DecodedContract decodedContract) {
    NftContract.MintRpc mintRpc = NftContract.MintRpc.deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));
    NftMintResponse nftMintResponse = new NftMintResponse(mintRpc.to().writeAsString(), mintRpc.tokenId(), mintRpc.tokenUri(), decodedContract.contractAddress().writeAsString());
    return new DecodedTransactions<>("nftMint", nftMintResponse);
  }

  public DecodedTransactions<NftBurnResponse> nftBurn(BlockchainUtils.DecodedContract decodedContract) {
    NftContract.BurnRpc burnRpc = NftContract.BurnRpc.deserializeRpc(HexFormat.of().parseHex(decodedContract.payload()));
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
        DecodedTransactions<NftMintResponse> decodedTransactions = nftMint(decodedContract);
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

  public TokenContractData getTokenDetailsDetails(String contractAddress) {
    return new TokenContractData(BlockchainUtils.getNftV1Balance(contractAddress), contractAddress, "MPC721V1");
  }

  public NftMintResponseNew getTokenDetailsDetailsRaw(String contractAddress) {
    var contractDetails = BlockchainUtils.getAbi(contractAddress);
    ContractState cs = BlockchainUtils.getGetContractstate(contractAddress);
    if (contractDetails.abi() == null || Objects.equals(contractDetails.abi(), "")) {
      throw new RuntimeException("Failed to get abi " + contractAddress);
    }

    NftContract.NFTContractState tokenState = NftContract.NFTContractState.deserialize(new StateBytes(Base64.getDecoder().decode(contractDetails.state())), cs);
    if (tokenState == null) {
      return null;
    }

    return new NftMintResponseNew(tokenState, "TokenMintUn");
  }
}

