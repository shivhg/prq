package decodeEvents;

import java.math.BigInteger;

public record TokenTransferFromResponse(String from, String to, BigInteger amount, String contractAddress) implements ContractDecodedResponse {
  @Override
  public String getType() {
    return "TokenTransferFromResponse";
  }
}

