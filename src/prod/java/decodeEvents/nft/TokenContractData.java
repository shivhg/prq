package decodeEvents.nft;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import com.partisiablockchain.BlockchainAddress;

public record TokenContractData(Map<BigInteger, String> state, String contractAddress, String contractType){}