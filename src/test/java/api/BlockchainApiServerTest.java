package api;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Base64;

import org.bouncycastle.util.encoders.Hex;
import org.junit.jupiter.api.Test;

class BlockchainApiServerTest {
  @Test
  void name() {
//    System.out.println(Base64.getDecoder().decode("sF+tc1z1AQWm2UoklDS6+r8wRuU="));

    String identifierString = "UW1hUVQ0cWt3RWpta1lpTQ=="; // Your identifier string
    byte[] decodedBytes = Base64.getDecoder().decode(identifierString); // Decode from Base64
    String hexString = Hex.toHexString(decodedBytes); // Convert to Hex string
    System.out.println("Hex String: " + hexString);

  }
}
