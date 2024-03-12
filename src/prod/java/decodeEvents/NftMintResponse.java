package decodeEvents;

import java.math.BigInteger;
import java.util.Base64;

import org.bouncycastle.util.encoders.Hex;

public record NftMintResponse(String to, BigInteger tokenId, byte[] tokenUri,
                              String contractAddress) implements ContractDecodedResponse {
  @Override
  public String getType() {
    return "NftMintResponse";
  }

  public String getTokenUriStr() {
    return Hex.encode(Base64.getEncoder().encodeToString(tokenUri).getBytes()).toString();
  }
}

