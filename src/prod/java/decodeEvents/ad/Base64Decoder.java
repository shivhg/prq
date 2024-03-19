package decodeEvents.ad;

import java.math.BigInteger;
import java.util.Base64;

public class Base64Decoder {
  public static void main(String[] args) {
    String[] base64Strings = {
      "Aw==",  // 3
      "Bg==",  // 6
      "CQ==",  // 9
      "k+IO==", // 9691662
      "6AM==", // 59395
      "4C4"   // 57390
    };

    for (String base64String : base64Strings) {
      try {
        BigInteger number = decodeBase64ToNumber(base64String);
        System.out.println(number);
      } catch (IllegalArgumentException e) {
        System.out.println("Error decoding: " + e.getMessage());
      }
    }
  }

  public static BigInteger decodeBase64ToNumber(String base64String) {
    // Remove padding characters if present
    base64String = removePadding(base64String);

    // Decode Base64 string
    byte[] decodedBytes = Base64.getDecoder().decode(base64String);

    // Convert bytes to BigInteger
    return new BigInteger(decodedBytes);
  }

  public static String removePadding(String base64String) {
    // Remove padding characters ('=')
    return base64String.replaceAll("=", "");
  }
}
