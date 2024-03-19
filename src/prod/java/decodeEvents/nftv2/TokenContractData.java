package decodeEvents.nftv2;

import com.partisiablockchain.language.NftContract;
import com.partisiablockchain.language.NftV2Contract;

public record TokenContractData(NftV2Contract.NFTContractState state, String contractAddress) { }
