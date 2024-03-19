package decodeEvents.token;

import com.partisiablockchain.language.TokenContract;

public record TokenMintResponse(TokenContract.TokenState state, String contractAddress) { }

