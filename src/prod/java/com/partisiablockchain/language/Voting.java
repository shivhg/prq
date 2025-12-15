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
import com.partisiablockchain.language.abiclient.rpc.RpcBuilder;
import com.partisiablockchain.language.abiclient.rpc.RpcReader;
import com.partisiablockchain.language.abiclient.state.StateBytes;
import com.partisiablockchain.language.abiclient.state.StateReader;
import com.partisiablockchain.language.abiclient.value.ScValue;
import com.partisiablockchain.language.abiclient.value.ScValueEnum;
import com.partisiablockchain.language.abiclient.value.ScValueOption;
import com.partisiablockchain.language.abiclient.value.ScValueStruct;
import com.partisiablockchain.language.codegenlib.AbiGenerated;
import com.partisiablockchain.language.abimodel.model.FileAbi;
import com.partisiablockchain.language.abimodel.model.TransactionKind;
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
public final class Voting {

  static FileAbi fileAbi = new AbiParser(HexFormat.of().parseHex(
            "504243414249090000050000000000020100000009566f74655374617465000000050000000b70726f706f73616c5f69640400000006766f746572730e0d00000013646561646c696e655f7574635f6d696c6c69730900000005766f7465730f0d0c00000006726573756c74120c01000000095369676e6174757265000000030000000b7265636f766572795f6964010000000776616c75655f7211200000000776616c75655f73112000000003010000000a696e697469616c697a65ffffffff0f000000030000000b70726f706f73616c5f69640400000006766f746572730e0d00000013646561646c696e655f7574635f6d696c6c6973090200000004766f7465010000000100000004766f74650c0200000005636f756e7402000000000000"
          )).parseAbi();

  @AbiGenerated
  public record VoteState(long proposalId, List<BlockchainAddress> voters, long deadlineUtcMillis, Map<BlockchainAddress, Boolean> votes, Boolean result) {
    private static VoteState fromScValue(ScValueStruct structValue) {
      return new VoteState(
        structValue.getFieldValue("proposal_id").u64Value(),
        structValue.getFieldValue("voters").vecValue().values().stream().map(sc1 -> BlockchainAddress.read(SafeDataInputStream.createFromBytes(sc1.addressValue().bytes()))).toList(),
        structValue.getFieldValue("deadline_utc_millis").i64Value(),
        structValue.getFieldValue("votes").mapValue().map().entrySet().stream().collect(Collectors.toMap(k2 -> BlockchainAddress.read(SafeDataInputStream.createFromBytes(k2.getKey().addressValue().bytes())), v3 -> v3.getValue().boolValue())),
        structValue.getFieldValue("result").optionValue().valueOrNull(sc4 -> sc4.boolValue())
      );
    }

    public static VoteState deserialize(StateBytes state) {
      var structValue = StateReader.create(state.state(), fileAbi.contract(), state.avlTrees()).readState();
      return VoteState.fromScValue(structValue);
    }

  }

  @AbiGenerated
  public record Signature(byte recoveryId, byte[] valueR, byte[] valueS) {
    private static Signature fromScValue(ScValueStruct structValue) {
      return new Signature(
        structValue.getFieldValue("recovery_id").u8Value(),
        structValue.getFieldValue("value_r").vecU8Value(),
        structValue.getFieldValue("value_s").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public record InitializeRpc(long proposalId, List<BlockchainAddress> voters, long deadlineUtcMillis) {
    public static InitializeRpc deserializeRpc(byte[] bytes) {
      var fnValue = RpcReader.create(bytes, fileAbi, TransactionKind.Init).readRpc();
      return new InitializeRpc(
        fnValue.get(0).u64Value(),
        fnValue.get(1).vecValue().values().stream().map(sc5 -> BlockchainAddress.read(SafeDataInputStream.createFromBytes(sc5.addressValue().bytes()))).toList(),
        fnValue.get(2).i64Value()
      );
    }

  }

  public static byte[] initialize(long proposalId, List<BlockchainAddress> voters, long deadlineUtcMillis) {
    RpcBuilder fnBuilder = new RpcBuilder(fileAbi.contract(), "initialize");
    fnBuilder.addU64(proposalId);
    var vecBuilder6 = fnBuilder.addVec();
    for (var vecEntry7 : voters) {
      vecBuilder6.addAddress(SafeDataOutputStream.serialize(vecEntry7::write));
    }
    fnBuilder.addI64(deadlineUtcMillis);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record VoteRpc(boolean vote) {
    public static VoteRpc deserializeRpc(byte[] bytes) {
      var fnValue = RpcReader.create(bytes, fileAbi, TransactionKind.Action).readRpc();
      return new VoteRpc(
        fnValue.get(0).boolValue()
      );
    }

  }

  public static byte[] vote(boolean vote) {
    RpcBuilder fnBuilder = new RpcBuilder(fileAbi.contract(), "vote");
    fnBuilder.addBool(vote);
    return fnBuilder.getBytes();
  }

  @AbiGenerated
  public record CountRpc() {
    public static CountRpc deserializeRpc(byte[] bytes) {
      var fnValue = RpcReader.create(bytes, fileAbi, TransactionKind.Action).readRpc();
      return new CountRpc(
      );
    }

  }

  public static byte[] count() {
    RpcBuilder fnBuilder = new RpcBuilder(fileAbi.contract(), "count");
    return fnBuilder.getBytes();
  }

}