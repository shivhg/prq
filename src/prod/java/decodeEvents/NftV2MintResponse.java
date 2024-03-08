package decodeEvents;

import java.math.BigInteger;

public record NftV2MintResponse(String to, BigInteger tokenId, String tokenUri,
                                String contractAddress) implements ContractDecodedResponse {
  @Override
  public String getType() {
    return "NftV2MintResponse";
  }
}

