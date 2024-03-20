package decodeEvents.nft;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import com.partisiablockchain.BlockchainAddress;

public class TokenContractData {
  private Map<BigInteger, BlockchainAddress> state;
  private String contractAddress;
  private String contractType;

  // Constructor
  public TokenContractData(Map<BigInteger, BlockchainAddress> state, String contractAddress, String contractType) {
    this.state = state;
    this.contractAddress = contractAddress;
    this.contractType = contractType;
  }

  // Getters and Setters
  public Map<BigInteger, String> getStateAsString() {
    Map<BigInteger, String> stateAsString = new HashMap<>();
    for (Map.Entry<BigInteger, BlockchainAddress> entry : state.entrySet()) {
       stateAsString.put(entry.getKey(), entry.getValue().writeAsString());
    }
    return stateAsString;
  }

  public void setState(Map<BigInteger, BlockchainAddress> state) {
    this.state = state;
  }

  public String getContractAddress() {
    return contractAddress;
  }

  public void setContractAddress(String contractAddress) {
    this.contractAddress = contractAddress;
  }

  public String getContractType() {
    return contractType;
  }

  public void setContractType(String contractType) {
    this.contractType = contractType;
  }

  // Additional methods as needed
}
