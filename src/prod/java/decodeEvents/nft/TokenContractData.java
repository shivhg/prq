package decodeEvents.nftv2;

import com.partisiablockchain.language.NftContract;

public record TokenContractData(NftContract.NFTContractState state, String contractAddress) { }
