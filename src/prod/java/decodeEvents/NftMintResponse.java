package decodeEvents;

import java.math.BigInteger;

public record NftMintResponse(String to, BigInteger tokenId, byte[] tokenUri,
                              String contractAddress) implements ContractDecodedResponse {
  @Override
  public String getType() {
    return "NftMintResponse";
  }
}

