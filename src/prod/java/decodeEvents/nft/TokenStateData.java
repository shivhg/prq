package decodeEvents.nft;

import com.partisiablockchain.language.NftContract;

public record TokenStateData(NftContract.NFTContractState state, String contractAddress) { }
