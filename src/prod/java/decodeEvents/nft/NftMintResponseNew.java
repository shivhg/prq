package decodeEvents.nft;

import com.partisiablockchain.language.NftContract;

public record NftMintResponseNew(NftContract.NFTContractState tokenState, String tokenMintUn){}
