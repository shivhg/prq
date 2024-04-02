package decodeEvents.token;

import com.partisiablockchain.language.TokenContract;
import com.partisiablockchain.language.TokenV2;

public record TokenMintResponse(TokenContract.TokenState state, String actionName) { }

