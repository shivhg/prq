package decodeEvents.avldecoder;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.partisiablockchain.BlockchainAddress;
import com.partisiablockchain.client.BlockchainClient;
import com.partisiablockchain.language.abiclient.state.StateReader;
import com.partisiablockchain.language.abimodel.model.TypeSpec;
import com.partisiablockchain.language.abimodel.model.ContractAbi;
import com.secata.stream.SafeDataInputStream;
import com.secata.stream.SafeDataOutputStream;

/**
 * This example demonstrates how to get the state of an MPC20-v2 contract. Specifically how to query
 * the reader node for specific entries of an AvlTreeMap.
 */
public final class AvlTreeStateQuery {
  public static final BlockchainAddress CONTRACT_ADDRESS =
    BlockchainAddress.fromString("02e1e09358e543e8b1cf97d5e19d5b287983cee8f6");

  /**
   * Main.
   *
   * @param args args
   */
  public static void main(String[] args) {
    String NodeEndpoint = "https://node1.testnet.partisiablockchain.com";
    BlockchainAddress contractAddress = BlockchainAddress.fromString("023857bf14780a56838c9bd66e2dba57df67510b47");


    var a = getBalancesNft(NodeEndpoint, contractAddress);
    System.out.println(a.toString());

  }

  private static void getBalances(String NodeEndpoint, BlockchainAddress contractAddress) {
    final BlockchainClient blockchainClient =
      BlockchainClient.create(NodeEndpoint, 3);

    // It is also possible to query multiple avl entries at once using the getNextN endpoint
    // Using this it is possible to iterate through all entries
    System.out.println("\nFirst 100 balances:");
    BlockchainAddress lastKey = null;
    for (int i = 0; i < 10; i++) {
      List<Map.Entry<BlockchainAddress, BigInteger>> entries =
        readTenBalances(blockchainClient, 0, lastKey, contractAddress);
      for (Map.Entry<BlockchainAddress, BigInteger> entry : entries) {
        System.out.printf("%s: %d%n", entry.getKey().writeAsString(), entry.getValue());
      }

      if (entries.size() < 100) {
        break;
      }
      lastKey = entries.get(entries.size() - 1).getKey();
    }
  }

  /**
   * Gets the value of a specific address in the balance map.
   *
   * @param blockchainClient blockchain client
   * @param balancesTreeId   tree id
   * @param address          address
   * @return corresponding value
   */
  public static BigInteger readBalance(
    BlockchainClient blockchainClient, int balancesTreeId, BlockchainAddress address) {
    byte[] keyBytes = SafeDataOutputStream.serialize(address::write);
    byte[] valueBytes =
      blockchainClient
        .getContractStateAvlValue(CONTRACT_ADDRESS, balancesTreeId, keyBytes)
        .data();
    return StateReader.create(valueBytes, null, null).readSimpleType(TypeSpec.TypeIndex.u128).u128Value();
  }

  /**
   * Gets the allowance of an owner, spender pair in the allowed map.
   *
   * @param blockchainClient blockchain client
   * @param allowedTreeId    tree id
   * @param owner            address
   * @param spender          address
   * @return corresponding allowance
   */
  public static BigInteger readAllowance(
    BlockchainClient blockchainClient,
    int allowedTreeId,
    BlockchainAddress owner,
    BlockchainAddress spender) {
    byte[] keyBytes =
      SafeDataOutputStream.serialize(
        (stream) -> {
          owner.write(stream);
          spender.write(stream);
        });
    byte[] valueBytes =
      blockchainClient.getContractStateAvlValue(CONTRACT_ADDRESS, allowedTreeId, keyBytes).data();
    return StateReader.create(valueBytes, null, null).readSimpleType(TypeSpec.TypeIndex.u128).u128Value();
  }

  /**
   * Gets the next ten entries in the balance map starting from the start address. If start is null
   * then get the first 10 entries.
   *
   * @param blockchainClient blockchain client
   * @param balancesTreeId   tree id
   * @param start            start address
   * @return next ten entries
   */
  public static List<Map.Entry<BlockchainAddress, BigInteger>> readTenBalances(
    BlockchainClient blockchainClient, int balancesTreeId, BlockchainAddress start, BlockchainAddress contractAddress) {
    byte[] startBytes = start == null ? null : SafeDataOutputStream.serialize(start::write);
    List<Map.Entry<byte[], byte[]>> nextN =
      blockchainClient.getContractStateAvlNextN(contractAddress, balancesTreeId, startBytes, 100);


    return nextN.stream()
      .map(
        entry ->
          Map.entry(
            SafeDataInputStream.readFully(entry.getKey(), BlockchainAddress::read),
            StateReader.create(entry.getValue(), null, null)
              .readSimpleType(TypeSpec.TypeIndex.u128)
              .u128Value()))
      .toList();
  }


  private static Map<String, BlockchainAddress> getBalancesNft(String NodeEndpoint, BlockchainAddress contractAddress) {
    final BlockchainClient blockchainClient =
      BlockchainClient.create(NodeEndpoint, 3);
    Map<String, BlockchainAddress> balancesMap = new HashMap<>();


    // It is also possible to query multiple avl entries at once using the getNextN endpoint
    // Using this it is possible to iterate through all entries
    System.out.println("\nFirst 100 balances:");
    String lastKey = null;
    for (int i = 0; i < 10; i++) {
      List<Map.Entry<String, BlockchainAddress>> entries =
        readTenBalancesNft(blockchainClient, 0, lastKey, contractAddress);
      for (Map.Entry<String, BlockchainAddress> entry : entries) {
        balancesMap.put(entry.getKey().toString(), entry.getValue());
      }

      if (entries.size() < 100) {
        break;
      }
      lastKey = entries.get(entries.size() - 1).getKey();
    }

    return balancesMap;
  }

  public static List<Map.Entry<String, BlockchainAddress>> readTenBalancesNft(
    BlockchainClient blockchainClient, int balancesTreeId, String start, BlockchainAddress contractAddress) {
    byte[] startBytes = start == null ? null : start.getBytes();
    List<Map.Entry<byte[], byte[]>> nextN =
      blockchainClient.getContractStateAvlNextN(contractAddress, balancesTreeId, startBytes, 100);


    return nextN.stream()
      .map(
        entry ->
          Map.entry(
            base64ToHex(entry.getKey()),
            SafeDataInputStream.readFully(entry.getValue(), BlockchainAddress::read)
          ))
      .toList();
  }


  public static String base64ToHex(byte[] decodedBytes) {
    // Convert decoded bytes to a decimal string
    int i = decodedBytes.length - 1;
    // Find the position of the last non-zero byte
    while (i >= 0 && decodedBytes[i] == 0) {
      --i;
    }

    // If all bytes are zeros, return "0"
    if (i == -1) return "0";

    // Copy only the relevant part of the byte array
    byte[] trimmedBytes = Arrays.copyOf(decodedBytes, i + 1);

    // Convert the trimmed byte array to a decimal string using BigInteger
    BigInteger number = new BigInteger(1, trimmedBytes);
    return number.toString();
  }

}


