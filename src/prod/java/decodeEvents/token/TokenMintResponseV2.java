package decodeEvents.token;

import com.partisiablockchain.language.TokenV2;

public record TokenMintResponseV2(TokenV2.TokenState state, String actionName) { }
