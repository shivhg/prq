package decodeEvents.nftv2;

import com.partisiablockchain.language.NftContract;
import com.partisiablockchain.language.NftV2Contract;

public record NftMintResponse(NftV2Contract.NFTContractState tokenState, String tokenMintUn) {}
