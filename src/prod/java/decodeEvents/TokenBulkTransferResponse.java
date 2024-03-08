package decodeEvents;

import java.util.List;

public record TokenBulkTransferResponse(List<TokenSingleTransferResponse> transfers) implements ContractDecodedResponse {
  @Override
  public String getType() {
    return "TokenBulkTransferResponse";
  }
}

