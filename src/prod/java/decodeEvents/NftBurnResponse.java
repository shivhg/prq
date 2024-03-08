package decodeEvents;

import java.math.BigInteger;

public record NftBurnResponse(BigInteger tokenId, String contractAddress) implements ContractDecodedResponse {
  @Override
  public String getType() {
    return "NftBurnResponse";
  }
}

