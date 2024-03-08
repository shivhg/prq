package decodeEvents;

import java.math.BigInteger;

public record TokenSingleTransferResponse(String to, BigInteger amount, String contractAddress) {
}

