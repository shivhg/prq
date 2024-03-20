package decodeEvents.token;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import com.partisiablockchain.BlockchainAddress;

public record TokenStateResponse(java.util.Map<com.partisiablockchain.BlockchainAddress, java.math.BigInteger> state, String contractAddress,
                                 String contractType) {
  public HashMap<String, BigInteger> getState() {
    var map = new HashMap<String, BigInteger>();
    for (Map.Entry<BlockchainAddress, BigInteger> entry : state.entrySet()) {
      map.put(entry.getKey().writeAsString(), entry.getValue());
    }
    return map;
  }
}
