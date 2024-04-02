// This file is auto-generated from an abi-file using abi-client's AbiCodeGen.
package com.partisiablockchain.language;

import com.partisiablockchain.BlockchainAddress;
import com.partisiablockchain.crypto.BlockchainPublicKey;
import com.partisiablockchain.crypto.BlsPublicKey;
import com.partisiablockchain.crypto.BlsSignature;
import com.partisiablockchain.crypto.Hash;
import com.partisiablockchain.crypto.Signature;
import com.partisiablockchain.language.abiclient.BigEndianReader;
import com.partisiablockchain.language.abiclient.builder.AbstractBuilder;
import com.partisiablockchain.language.abiclient.builder.StructProducer;
import com.partisiablockchain.language.abiclient.rpc.FnRpcBuilder;
import com.partisiablockchain.language.abiclient.rpc.RpcReader;
import com.partisiablockchain.language.abiclient.state.StateBytes;
import com.partisiablockchain.language.abiclient.state.StateReader;
import com.partisiablockchain.language.abiclient.value.ScValue;
import com.partisiablockchain.language.abiclient.value.ScValueEnum;
import com.partisiablockchain.language.abiclient.value.ScValueOption;
import com.partisiablockchain.language.abiclient.value.ScValueStruct;
import com.partisiablockchain.language.abicodegen.AbiGenerated;
import com.partisiablockchain.language.abimodel.model.FileAbi;
import com.partisiablockchain.language.abimodel.model.FnKind;
import com.partisiablockchain.language.abimodel.model.NamedTypeRef;
import com.partisiablockchain.language.abimodel.parser.AbiParser;
import com.secata.stream.BigEndianByteOutput;
import com.secata.stream.SafeDataInputStream;
import com.secata.stream.SafeDataOutputStream;
import java.math.BigInteger;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@AbiGenerated
public final class TokenV2 {

  static FileAbi fileAbi = new AbiParser(HexFormat.of().parseHex(
            "5042434142490a020005040000000006010000000e416c6c6f7765644164647265737300000002000000056f776e65720d000000077370656e6465720d01000000085472616e736665720000000200000002746f0d00000006616d6f756e7405010000000a546f6b656e537461746500000007000000046e616d650b00000008646563696d616c73010000000673796d626f6c0b000000056f776e65720d0000000c746f74616c5f737570706c79050000000862616c616e636573190d0500000007616c6c6f7765641900000501000000134576656e74537562736372697074696f6e496400000001000000067261775f696408010000000f45787465726e616c4576656e74496400000001000000067261775f696408010000000b536563726574566172496400000001000000067261775f69640300000007010000000a696e697469616c697a65ffffffff0f00000004000000046e616d650b0000000673796d626f6c0b00000008646563696d616c73010000000c746f74616c5f737570706c790502000000087472616e73666572010000000200000002746f0d00000006616d6f756e7405020000000d62756c6b5f7472616e736665720200000001000000097472616e73666572730e0001020000000d7472616e736665725f66726f6d03000000030000000466726f6d0d00000002746f0d00000006616d6f756e7405020000001262756c6b5f7472616e736665725f66726f6d04000000020000000466726f6d0d000000097472616e73666572730e00010200000007617070726f76650500000002000000077370656e6465720d00000006616d6f756e74050200000010617070726f76655f72656c61746976650700000002000000077370656e6465720d0000000564656c74610a0002"
          )).parseAbi();

  @AbiGenerated
  public record AllowedAddress(BlockchainAddress owner, BlockchainAddress spender) {
    private static AllowedAddress fromScValue(ScValueStruct structValue) {
      return new AllowedAddress(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("owner").addressValue().bytes())),
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("spender").addressValue().bytes()))
      );
    }

  }

  @AbiGenerated
  public record Transfer(BlockchainAddress to, BigInteger amount) {
    public void buildRpc(AbstractBuilder builder) {
      var structBuilder = builder.addStruct();
      structBuilder.addAddress(SafeDataOutputStream.serialize(to::write));
      structBuilder.addU128(amount);
    }

    private static Transfer fromScValue(ScValueStruct structValue) {
      return new Transfer(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("to").addressValue().bytes())),
        structValue.getFieldValue("amount").u128Value()
      );
    }

  }

  @AbiGenerated
  public record TokenState(String name, byte decimals, String symbol, BlockchainAddress owner, BigInteger totalSupply, Map<BlockchainAddress, BigInteger> balances, Map<AllowedAddress, BigInteger> allowed) {
    private static TokenState fromScValue(ScValueStruct structValue) {
      return new TokenState(
        structValue.getFieldValue("name").stringValue(),
        structValue.getFieldValue("decimals").u8Value(),
        structValue.getFieldValue("symbol").stringValue(),
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("owner").addressValue().bytes())),
        structValue.getFieldValue("total_supply").u128Value(),
        structValue.getFieldValue("balances").avlTreeMapValue().mapKeysValues(k1 -> BlockchainAddress.read(SafeDataInputStream.createFromBytes(k1.addressValue().bytes())), v2 -> v2.u128Value()),
        structValue.getFieldValue("allowed").avlTreeMapValue().mapKeysValues(k3 -> AllowedAddress.fromScValue(k3.structValue()), v4 -> v4.u128Value())
      );
    }

    public int getDecimals() {
      return TokenContract.TokenState.byteToUnsignedInt(this.decimals);
    }

    public String getOwnerAddress() {
      return owner.writeAsString();
    }


    public static TokenState deserialize(StateBytes state) {
      var structValue = new StateReader(state.state(), fileAbi.contract(), state.avlTrees()).readState();
      return TokenState.fromScValue(structValue);
    }

  }

  @AbiGenerated
  public record EventSubscriptionId(int rawId) {
    private static EventSubscriptionId fromScValue(ScValueStruct structValue) {
      return new EventSubscriptionId(
        structValue.getFieldValue("raw_id").i32Value()
      );
    }

  }

  @AbiGenerated
  public record ExternalEventId(int rawId) {
    private static ExternalEventId fromScValue(ScValueStruct structValue) {
      return new ExternalEventId(
        structValue.getFieldValue("raw_id").i32Value()
      );
    }

  }

  @AbiGenerated
  public record SecretVarId(int rawId) {
    private static SecretVarId fromScValue(ScValueStruct structValue) {
      return new SecretVarId(
        structValue.getFieldValue("raw_id").u32Value()
      );
    }

  }

  @AbiGenerated
  public record InitializeRpc(String name, String symbol, byte decimals, BigInteger totalSupply) {
    public static InitializeRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Init).readRpc();
      return new InitializeRpc(
        fnValue.get(0).stringValue(),
        fnValue.get(1).stringValue(),
        fnValue.get(2).u8Value(),
        fnValue.get(3).u128Value()
      );
    }

  }

  public static byte[] initialize(String name, String symbol, byte decimals, BigInteger totalSupply) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("initialize", fileAbi.contract());
    fnBuilder.addString(name);
    fnBuilder.addString(symbol);
    fnBuilder.addU8(decimals);
    fnBuilder.addU128(totalSupply);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record TransferRpc(BlockchainAddress to, BigInteger amount) {
    public static TransferRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new TransferRpc(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(0).addressValue().bytes())),
        fnValue.get(1).u128Value()
      );
    }

  }

  public static byte[] transfer(BlockchainAddress to, BigInteger amount) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("transfer", fileAbi.contract());
    fnBuilder.addAddress(SafeDataOutputStream.serialize(to::write));
    fnBuilder.addU128(amount);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record BulkTransferRpc(List<Transfer> transfers) {
    public static BulkTransferRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new BulkTransferRpc(
        fnValue.get(0).vecValue().values().stream().map(sc5 -> Transfer.fromScValue(sc5.structValue())).toList()
      );
    }

  }

  public static byte[] bulkTransfer(List<Transfer> transfers) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("bulk_transfer", fileAbi.contract());
    var vecBuilder6 = fnBuilder.addVec();
    for (var vecEntry7 : transfers) {
            vecEntry7.buildRpc(vecBuilder6);
    }
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record TransferFromRpc(BlockchainAddress from, BlockchainAddress to, BigInteger amount) {
    public static TransferFromRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new TransferFromRpc(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(0).addressValue().bytes())),
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(1).addressValue().bytes())),
        fnValue.get(2).u128Value()
      );
    }

  }

  public static byte[] transferFrom(BlockchainAddress from, BlockchainAddress to, BigInteger amount) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("transfer_from", fileAbi.contract());
    fnBuilder.addAddress(SafeDataOutputStream.serialize(from::write));
    fnBuilder.addAddress(SafeDataOutputStream.serialize(to::write));
    fnBuilder.addU128(amount);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record BulkTransferFromRpc(BlockchainAddress from, List<Transfer> transfers) {
    public static BulkTransferFromRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new BulkTransferFromRpc(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(0).addressValue().bytes())),
        fnValue.get(1).vecValue().values().stream().map(sc8 -> Transfer.fromScValue(sc8.structValue())).toList()
      );
    }

  }

  public static byte[] bulkTransferFrom(BlockchainAddress from, List<Transfer> transfers) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("bulk_transfer_from", fileAbi.contract());
    fnBuilder.addAddress(SafeDataOutputStream.serialize(from::write));
    var vecBuilder9 = fnBuilder.addVec();
    for (var vecEntry10 : transfers) {
            vecEntry10.buildRpc(vecBuilder9);
    }
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record ApproveRpc(BlockchainAddress spender, BigInteger amount) {
    public static ApproveRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new ApproveRpc(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(0).addressValue().bytes())),
        fnValue.get(1).u128Value()
      );
    }

  }

  public static byte[] approve(BlockchainAddress spender, BigInteger amount) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("approve", fileAbi.contract());
    fnBuilder.addAddress(SafeDataOutputStream.serialize(spender::write));
    fnBuilder.addU128(amount);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record ApproveRelativeRpc(BlockchainAddress spender, BigInteger delta) {
    public static ApproveRelativeRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new ApproveRelativeRpc(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(0).addressValue().bytes())),
        fnValue.get(1).i128Value()
      );
    }

  }

  public static byte[] approveRelative(BlockchainAddress spender, BigInteger delta) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("approve_relative", fileAbi.contract());
    fnBuilder.addAddress(SafeDataOutputStream.serialize(spender::write));
    fnBuilder.addI128(delta);
    return fnBuilder.getBytes();
  }

}