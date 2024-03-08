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
public final class NftV2Contract {

  static FileAbi fileAbi = new AbiParser(HexFormat.of().parseHex(
            "5042434142490a02000504000000000601000000104f70657261746f72417070726f76616c00000002000000056f776e65720d000000086f70657261746f720d0100000004556e69740000000001000000104e4654436f6e7472616374537461746500000008000000046e616d650b0000000673796d626f6c0b000000066f776e65727319050d0000000f746f6b656e5f617070726f76616c7319050d000000126f70657261746f725f617070726f76616c7319000000010000000c7572695f74656d706c6174650b00000011746f6b656e5f7572695f64657461696c7319050b0000000e636f6e74726163745f6f776e65720d010000000b536563726574566172496400000001000000067261775f69640301000000134576656e74537562736372697074696f6e496400000001000000067261775f696408010000000f45787465726e616c4576656e74496400000001000000067261775f69640800000006010000000a696e697469616c697a65ffffffff0f00000003000000046e616d650b0000000673796d626f6c0b0000000c7572695f74656d706c6174650b0200000007617070726f7665050000000200000008617070726f766564120d00000008746f6b656e5f69640502000000147365745f617070726f76616c5f666f725f616c6c0700000002000000086f70657261746f720d00000008617070726f7665640c020000000d7472616e736665725f66726f6d03000000030000000466726f6d0d00000002746f0d00000008746f6b656e5f69640502000000046d696e74010000000300000002746f0d00000008746f6b656e5f69640500000009746f6b656e5f7572690b02000000046275726e080000000100000008746f6b656e5f6964050002"
          )).parseAbi();

  @AbiGenerated
  public record OperatorApproval(BlockchainAddress owner, BlockchainAddress operator) {
    private static OperatorApproval fromScValue(ScValueStruct structValue) {
      return new OperatorApproval(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("owner").addressValue().bytes())),
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("operator").addressValue().bytes()))
      );
    }

  }

  @AbiGenerated
  public record Unit() {
    private static Unit fromScValue(ScValueStruct structValue) {
      return new Unit(
      );
    }

  }

  @AbiGenerated
  public record NFTContractState(String name, String symbol, Map<BigInteger, BlockchainAddress> owners, Map<BigInteger, BlockchainAddress> tokenApprovals, Map<OperatorApproval, Unit> operatorApprovals, String uriTemplate, Map<BigInteger, String> tokenUriDetails, BlockchainAddress contractOwner) {
    private static NFTContractState fromScValue(ScValueStruct structValue) {
      return new NFTContractState(
        structValue.getFieldValue("name").stringValue(),
        structValue.getFieldValue("symbol").stringValue(),
        structValue.getFieldValue("owners").avlTreeMapValue().mapKeysValues(k1 -> k1.u128Value(), v2 -> BlockchainAddress.read(SafeDataInputStream.createFromBytes(v2.addressValue().bytes()))),
        structValue.getFieldValue("token_approvals").avlTreeMapValue().mapKeysValues(k3 -> k3.u128Value(), v4 -> BlockchainAddress.read(SafeDataInputStream.createFromBytes(v4.addressValue().bytes()))),
        structValue.getFieldValue("operator_approvals").avlTreeMapValue().mapKeysValues(k5 -> OperatorApproval.fromScValue(k5.structValue()), v6 -> Unit.fromScValue(v6.structValue())),
        structValue.getFieldValue("uri_template").stringValue(),
        structValue.getFieldValue("token_uri_details").avlTreeMapValue().mapKeysValues(k7 -> k7.u128Value(), v8 -> v8.stringValue()),
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("contract_owner").addressValue().bytes()))
      );
    }

    public static NFTContractState deserialize(StateBytes state) {
      var structValue = new StateReader(state.state(), fileAbi.contract(), state.avlTrees()).readState();
      return NFTContractState.fromScValue(structValue);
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
  public record InitializeRpc(String name, String symbol, String uriTemplate) {
    public static InitializeRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Init).readRpc();
      return new InitializeRpc(
        fnValue.get(0).stringValue(),
        fnValue.get(1).stringValue(),
        fnValue.get(2).stringValue()
      );
    }

  }

  public static byte[] initialize(String name, String symbol, String uriTemplate) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("initialize", fileAbi.contract());
    fnBuilder.addString(name);
    fnBuilder.addString(symbol);
    fnBuilder.addString(uriTemplate);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record ApproveRpc(BlockchainAddress approved, BigInteger tokenId) {
    public static ApproveRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new ApproveRpc(
        fnValue.get(0).optionValue().valueOrNull(sc9 -> BlockchainAddress.read(SafeDataInputStream.createFromBytes(sc9.addressValue().bytes()))),
        fnValue.get(1).u128Value()
      );
    }

  }

  public static byte[] approve(BlockchainAddress approved, BigInteger tokenId) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("approve", fileAbi.contract());
    var optionBuilder10 = fnBuilder.addOption();
    if (approved != null) {
      optionBuilder10.addAddress(SafeDataOutputStream.serialize(approved::write));
    }
    fnBuilder.addU128(tokenId);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record SetApprovalForAllRpc(BlockchainAddress operator, boolean approved) {
    public static SetApprovalForAllRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new SetApprovalForAllRpc(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(0).addressValue().bytes())),
        fnValue.get(1).boolValue()
      );
    }

  }

  public static byte[] setApprovalForAll(BlockchainAddress operator, boolean approved) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("set_approval_for_all", fileAbi.contract());
    fnBuilder.addAddress(SafeDataOutputStream.serialize(operator::write));
    fnBuilder.addBool(approved);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record TransferFromRpc(BlockchainAddress from, BlockchainAddress to, BigInteger tokenId) {
    public static TransferFromRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new TransferFromRpc(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(0).addressValue().bytes())),
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(1).addressValue().bytes())),
        fnValue.get(2).u128Value()
      );
    }

  }

  public static byte[] transferFrom(BlockchainAddress from, BlockchainAddress to, BigInteger tokenId) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("transfer_from", fileAbi.contract());
    fnBuilder.addAddress(SafeDataOutputStream.serialize(from::write));
    fnBuilder.addAddress(SafeDataOutputStream.serialize(to::write));
    fnBuilder.addU128(tokenId);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record MintRpc(BlockchainAddress to, BigInteger tokenId, String tokenUri) {
    public static MintRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new MintRpc(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(fnValue.get(0).addressValue().bytes())),
        fnValue.get(1).u128Value(),
        fnValue.get(2).stringValue()
      );
    }

  }

  public static byte[] mint(BlockchainAddress to, BigInteger tokenId, String tokenUri) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("mint", fileAbi.contract());
    fnBuilder.addAddress(SafeDataOutputStream.serialize(to::write));
    fnBuilder.addU128(tokenId);
    fnBuilder.addString(tokenUri);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record BurnRpc(BigInteger tokenId) {
    public static BurnRpc deserializeRpc(byte[] bytes) {
      var fnValue = new RpcReader(bytes, fileAbi, FnKind.Action).readRpc();
      return new BurnRpc(
        fnValue.get(0).u128Value()
      );
    }

  }

  public static byte[] burn(BigInteger tokenId) {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("burn", fileAbi.contract());
    fnBuilder.addU128(tokenId);
    return fnBuilder.getBytes();
  }

}