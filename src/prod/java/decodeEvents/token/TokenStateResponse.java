package decodeEvents.token;

public record TokenStateResponse(java.util.Map<com.partisiablockchain.BlockchainAddress, java.math.BigInteger> state, String contractAddress,
                                 String contractType) { }
