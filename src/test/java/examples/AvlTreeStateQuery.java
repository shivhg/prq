package examples;

/*
 * Copyright (C) 2022 - 2023 Partisia Blockchain Foundation
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

import com.partisiablockchain.BlockchainAddress;
import com.partisiablockchain.client.BlockchainClient;
import com.partisiablockchain.dto.ContractState;
import com.partisiablockchain.language.abiclient.state.StateBytes;
import com.partisiablockchain.language.abiclient.state.StateReader;
import com.partisiablockchain.language.abiclient.value.ScValueStruct;
import com.partisiablockchain.language.abicodegen.TokenV2;
import com.partisiablockchain.language.abimodel.model.TypeSpec;
import com.partisiablockchain.language.abimodel.parser.AbiParser;
import com.secata.stream.SafeDataInputStream;
import com.secata.stream.SafeDataOutputStream;
import com.secata.tools.coverage.ExceptionConverter;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;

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
    final BlockchainClient blockchainClient =
        BlockchainClient.create("https://node1.testnet.partisiablockchain.com", 3);

    // Using stateOutput=binary we only get the state bytes.
    ContractState contractState =
        blockchainClient.getContractState(CONTRACT_ADDRESS, BlockchainClient.StateOutput.BINARY);
    byte[] stateBytes =
        ExceptionConverter.call(() -> contractState.serializedContract().binaryValue());

    // Codegen can deserialize normal state.
    TokenV2.TokenState state = TokenV2.TokenState.deserialize(new StateBytes(stateBytes));
    // Balance map is null because the balances are stored in an AVL tree
    System.out.printf("Balance map: %s%n", state.balances());
    // All other fields are available
    System.out.printf("name: %s%n", state.name());

    // To query an AVL tree map you need to know its tree id.
    // Tree ids are stored in the state, and can be read using a state reader.
    ScValueStruct scValueStruct =
        new StateReader(stateBytes, new AbiParser(contractState.abi()).parseAbi().contract())
            .readState();
    int balancesTreeId = scValueStruct.getFieldValue("balances").avlTreeMapValue().treeId();
    System.out.printf("balances tree id: %d%n", balancesTreeId);
    int allowedTreeId = scValueStruct.getFieldValue("allowed").avlTreeMapValue().treeId();
    System.out.printf("allowed tree id: %d%n", allowedTreeId);

    // Knowing the tree id you can then query specific entries through the blockchain client
    // Using it this way you have to (de)serialize to/from bytes yourself.
    BlockchainAddress queryAddress =
        BlockchainAddress.fromString("00db4eb445882bdb5c40c5959d1260d9383035b4e5");
    BigInteger value = readBalance(blockchainClient, balancesTreeId, queryAddress);
    System.out.printf("value: %d%n", value);

    BlockchainAddress owner =
        BlockchainAddress.fromString("00e72e44eab933faaf1fd4ce94bb57e08bff98a1ed");
    BlockchainAddress spender =
        BlockchainAddress.fromString("009a693442a90730e353490199aa71e87b75ac2e43");

    BigInteger allowedValue = readAllowance(blockchainClient, allowedTreeId, owner, spender);
    System.out.printf("allowed value: %d%n", allowedValue);

    // It is also possible to query multiple avl entries at once using the getNextN endpoint
    // Using this it is possible to iterate through all entries
    System.out.println("\nFirst 100 balances:");
    BlockchainAddress lastKey = null;
    for (int i = 0; i < 10; i++) {
      List<Map.Entry<BlockchainAddress, BigInteger>> entries =
          readTenBalances(blockchainClient, balancesTreeId, lastKey);
      lastKey = entries.get(entries.size() - 1).getKey();
      for (Map.Entry<BlockchainAddress, BigInteger> entry : entries) {
        System.out.printf("%s: %d%n", entry.getKey().writeAsString(), entry.getValue());
      }
    }
  }

  /**
   * Gets the value of a specific address in the balance map.
   *
   * @param blockchainClient blockchain client
   * @param balancesTreeId tree id
   * @param address address
   * @return corresponding value
   */
  public static BigInteger readBalance(
      BlockchainClient blockchainClient, int balancesTreeId, BlockchainAddress address) {
    byte[] keyBytes = SafeDataOutputStream.serialize(address::write);
    byte[] valueBytes =
        blockchainClient
            .getContractStateAvlValue(CONTRACT_ADDRESS, balancesTreeId, keyBytes)
            .data();
    return new StateReader(valueBytes, null).readSimpleType(TypeSpec.TypeIndex.u128).u128Value();
  }

  /**
   * Gets the allowance of an owner, spender pair in the allowed map.
   *
   * @param blockchainClient blockchain client
   * @param allowedTreeId tree id
   * @param owner address
   * @param spender address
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
    return new StateReader(valueBytes, null).readSimpleType(TypeSpec.TypeIndex.u128).u128Value();
  }

  /**
   * Gets the next ten entries in the balance map starting from the start address. If start is null
   * then get the first 10 entries.
   *
   * @param blockchainClient blockchain client
   * @param balancesTreeId tree id
   * @param start start address
   * @return next ten entries
   */
  public static List<Map.Entry<BlockchainAddress, BigInteger>> readTenBalances(
      BlockchainClient blockchainClient, int balancesTreeId, BlockchainAddress start) {
    byte[] startBytes = start == null ? null : SafeDataOutputStream.serialize(start::write);
    List<Map.Entry<byte[], byte[]>> nextN =
        blockchainClient.getContractStateAvlNextN(CONTRACT_ADDRESS, balancesTreeId, startBytes, 10);
    return nextN.stream()
        .map(
            entry ->
                Map.entry(
                    SafeDataInputStream.readFully(entry.getKey(), BlockchainAddress::read),
                    new StateReader(entry.getValue(), null)
                        .readSimpleType(TypeSpec.TypeIndex.u128)
                        .u128Value()))
        .toList();
  }
}
