//package decodeEvents.avldecoder;
//
//import java.math.BigInteger;
//import java.util.Base64;
//import java.util.HexFormat;
//
//import com.partisiablockchain.BlockchainAddress;
//import com.partisiablockchain.language.abiclient.state.StateReader;
//import com.partisiablockchain.language.abimodel.model.TypeSpec;
//import com.secata.stream.SafeDataInputStream;
//import org.junit.Test;
//
//public class AvlTreeStateQueryTest {
//
//  @Test
//  public void name() {
//    String s = "4C4AAAAAAAAAAAAAAAAAAA==";
//    byte[] decodedBytes = Base64.getDecoder().decode(s);
//
//    String hexString = new BigInteger(1, decodedBytes).toString(16);
//    System.out.println("Hexadecimal: " + hexString);
//
//
//    BigInteger stateReader = new StateReader(s.getBytes(), null).
//      readSimpleType(TypeSpec.TypeIndex.u128)
//      .u128Value();
//    var aa = SafeDataInputStream.readFully("APIQAY/O2Ey3LnBNpJ9qcFeoBfes".getBytes(), BlockchainAddress::read);
//    System.out.println(aa.writeAsString());
//    System.out.println(stateReader.toString());
//  }
//
//  public static String base64ToHex(String base64String) {
//    byte[] decodedBytes = Base64.getDecoder().decode(base64String);
//
//    // Convert decoded bytes to a hex string
//    StringBuilder hexStr = new StringBuilder();
//    for (byte b : decodedBytes) {
//      hexStr.append(String.format("%02x", b));
//    }
//
//    return hexStr.toString();
//  }
//
//
//
//
//  @Test
//  public void testBase64ToHexConversion() {
//    System.out.println(base64ToHex("AOcuROq5M/qvH9TOlLtX4Iv/mKHt"));
//    System.out.println(base64ToHex("AAAAAAAAAAAAAAAAAAAAAAAAAAAC"));
//    System.out.println(base64ToHex("APIQAY/O2Ey3LnBNpJ9qcFeoBfes"));
//
//  }
//
//  public static void main(String[] args) {
//    // converting balance from partisia blockchain to number
//    String aw = "Aw";
//
//    byte[] decodedBytes = Base64.getDecoder().decode(aw);
//    HexFormat.of().formatHex(decodedBytes);
//    var aa = new StateReader(decodedBytes, null)
//      .readSimpleType(TypeSpec.TypeIndex.u128)
//      .u128Value();
//    System.out.println(aa.toString());
////
////
//    System.out.println(decodeBase64ToNumber("Aw")); // Expected: 3
//    System.out.println(decodeBase64ToNumber("Bg")); // Expected: 6
//    System.out.println(decodeBase64ToNumber("CQ")); // Expected: 9
////    System.out.println(decodeBase64ToNumber("k+IO")); // Expected: 975507
////    System.out.println(decodeBase64ToNumber("6AM")); // Expected: 1000
//    System.out.println(decodeBase64ToNumber("4C4")); // Expected: 12000
//  }
//  public static long decodeBase64ToNumber(String base64String) {
//    byte[] decodedBytes = Base64.getDecoder().decode(base64String);
//
//    // Eliminate trailing zeros possibly representing padding
//    int endIndex = decodedBytes.length;
//    for (int i = decodedBytes.length - 1; i >= 0; i--) {
//      if (decodedBytes[i] != 0) {
//        endIndex = i + 1; // Adjust to include the last significant byte
//        break;
//      }
//    }
//
//    // Convert the significant bytes to a number
//    long result = 0;
//    for (int i = 0; i < endIndex; i++) {
//      result = (result << 8) + (decodedBytes[i] & 0xFF);
//    }
//
//    return result;
//  }
//}