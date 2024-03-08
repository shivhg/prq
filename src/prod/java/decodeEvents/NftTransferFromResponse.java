package decodeEvents;

import java.math.BigInteger;

public record NftTransferFromResponse(String from, String to, BigInteger tokenId, String contractAddress) {}

