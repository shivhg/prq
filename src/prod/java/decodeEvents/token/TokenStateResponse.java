package decodeEvents.token;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import com.partisiablockchain.BlockchainAddress;

public record TokenStateResponse(java.util.Map<String, java.math.BigInteger> state, String contractAddress,
                                 String contractType) {
}
