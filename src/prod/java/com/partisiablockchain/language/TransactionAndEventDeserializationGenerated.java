// This file is auto-generated from an abi-file using abi-client's AbiCodeGen.
package com.partisiablockchain.language;

import com.partisiablockchain.BlockchainAddress;
import com.partisiablockchain.crypto.Hash;
import com.partisiablockchain.crypto.Signature;
import com.partisiablockchain.language.abiclient.BigEndianReader;
import com.partisiablockchain.language.abiclient.rpc.FnRpcBuilder;
import com.partisiablockchain.language.abiclient.state.StateBytes;
import com.partisiablockchain.language.abiclient.state.StateReader;
import com.partisiablockchain.language.abiclient.value.ScValueEnum;
import com.partisiablockchain.language.abiclient.value.ScValueStruct;
import com.partisiablockchain.language.abicodegen.AbiGenerated;
import com.partisiablockchain.language.abimodel.model.FileAbi;
import com.partisiablockchain.language.abimodel.model.NamedTypeRef;
import com.partisiablockchain.language.abimodel.parser.AbiParser;
import com.secata.stream.SafeDataInputStream;

import java.util.HexFormat;
import java.util.List;

@AbiGenerated
public final class TransactionAndEventDeserializationGenerated {

  static FileAbi fileAbi = new AbiParser(HexFormat.of().parseHex(
            "5042434142490905000502000000003701000000115369676e65645472616e73616374696f6e00000002000000097369676e6174757265150000000a696e6e65725f7061727400010100000009496e6e6572506172740000000200000004636f726500020000000b7472616e73616374696f6e00030100000013436f72655472616e73616374696f6e5061727400000003000000056e6f6e6365090000000d76616c69645f746f5f74696d650900000004636f737409010000001f496e74657261637457697468436f6e74726163745472616e73616374696f6e000000020000000b636f6e74726163745f69640d000000077061796c6f61640e01010000000f45786563757461626c654576656e74000000020000000c6f726967696e5f7368617264120b000000116576656e745f7472616e73616374696f6e000501000000104576656e745472616e73616374696f6e000000070000000468617368130000000b696e6e65725f6576656e7400060000000b73686172645f726f757465002f0000000c636f6d6d69747465655f69640900000012676f7665726e616e63655f76657273696f6e0900000006686569676874010000000f72657475726e5f656e76656c6f7065120030020000000a496e6e65724576656e740000000400000701000802000903000a010000000b5472616e73616374696f6e0000000100000011696e6e65725f7472616e73616374696f6e000b010000000843616c6c6261636b000000010000001463616c6c6261636b5f746f5f636f6e7472616374000c010000000653797374656d0000000100000012696e6e65725f73797374656d5f6576656e74000d010000000453796e63000000010000000a73796e635f6576656e74002c0100000010496e6e65725472616e73616374696f6e000000030000000466726f6d0d00000004636f7374090000000b7472616e73616374696f6e0031010000001243616c6c6261636b546f436f6e74726163740000000500000007616464726573730d0000001363616c6c6261636b5f6964656e746966696572130000000466726f6d0d00000004636f7374090000000c63616c6c6261636b5f7270630e010200000010496e6e657253797374656d4576656e740000000c00000e01000f0200100300110400120500130600140700150800160900170a00180b0019010000000d4372656174654163636f756e7400000001000000146372656174655f6163636f756e745f6576656e74001a010000000e436865636b4578697374656e63650000000100000015636865636b5f6578697374656e63655f6576656e74001b010000000a5365744665617475726500000001000000117365745f666561747572655f6576656e74001c01000000165570646174654c6f63616c506c7567696e5374617465000000010000001f7570646174655f6c6f63616c5f706c7567696e5f73746174655f6576656e74001d0100000017557064617465476c6f62616c506c7567696e537461746500000001000000207570646174655f676c6f62616c5f706c7567696e5f73746174655f6576656e740023010000000c557064617465506c7567696e00000001000000137570646174655f706c7567696e5f6576656e740025010000000843616c6c6261636b000000010000000e63616c6c6261636b5f6576656e740026010000000b437265617465536861726400000001000000126372656174655f73686172645f6576656e740027010000000b52656d6f76655368617264000000010000001272656d6f76655f73686172645f6576656e740028010000001c557064617465436f6e7465787446726565506c7567696e537461746500000001000000207570646174655f636f6e746578745f667265655f706c7567696e5f7374617465002901000000155570677261646553797374656d436f6e7472616374000000010000001d757067726164655f73797374656d5f636f6e74726163745f6576656e74002a010000000e52656d6f7665436f6e7472616374000000010000000f72656d6f76655f636f6e7472616374002b01000000124372656174654163636f756e744576656e740000000100000009746f5f6372656174650d0100000013436865636b4578697374656e63654576656e74000000010000001b636f6e74726163745f6f725f6163636f756e745f616464726573730d010000000f536574466561747572654576656e7400000002000000036b65790b0000000576616c7565120b010000001b5570646174654c6f63616c506c7567696e53746174654576656e740000000200000011636861696e5f706c7567696e5f74797065001f00000006757064617465001e01000000164c6f63616c506c7567696e53746174655570646174650000000200000007636f6e746578740d000000037270630e01020000000f436861696e506c7567696e547970650000000300002001002102002201000000074163636f756e74000000000100000009436f6e73656e737573000000000100000007526f7574696e6700000000010000001c557064617465476c6f62616c506c7567696e53746174654576656e740000000200000011636861696e5f706c7567696e5f74797065001f0000000675706461746500240100000017476c6f62616c506c7567696e537461746555706461746500000001000000037270630e010100000011557064617465506c7567696e4576656e740000000300000011636861696e5f706c7567696e5f74797065001f000000036a6172120e010000000a696e766f636174696f6e0e01010000000d43616c6c6261636b4576656e74000000040000000f72657475726e5f656e76656c6f7065003000000015636f6d706c657465645f7472616e73616374696f6e1300000007737563636573730c0000000c72657475726e5f76616c75650e01010000001043726561746553686172644576656e74000000010000000873686172645f69640b010000001052656d6f766553686172644576656e74000000010000000873686172645f69640b010000001c557064617465436f6e7465787446726565506c7567696e53746174650000000200000011636861696e5f706c7567696e5f74797065001f000000037270630e01010000001a5570677261646553797374656d436f6e74726163744576656e74000000050000000c636f6e74726163745f6a61720e010000000a62696e6465725f6a61720e01000000036162690e01000000037270630e0100000010636f6e74726163745f616464726573730d010000000e52656d6f7665436f6e74726163740000000100000008636f6e74726163740d010000000953796e634576656e7400000003000000086163636f756e74730e002d00000009636f6e7472616374730e002e0000000d73746174655f73746f726167650e01010000000f4163636f756e745472616e736665720000000200000007616464726573730d000000056e6f6e6365090100000010436f6e74726163745472616e736665720000000300000007616464726573730d00000013636f6e74726163745f73746174655f686173681300000011706c7567696e5f73746174655f6861736813010000000a5368617264526f757465000000020000000c7461726765745f7368617264120b000000056e6f6e636509010000000e52657475726e456e76656c6f70650000000100000008636f6e74726163740d020000000b5472616e73616374696f6e00000002000032010033010000000e4465706c6f79436f6e7472616374000000010000001b6372656174655f636f6e74726163745f7472616e73616374696f6e00340100000010496e746572616374436f6e74726163740000000100000022696e7465726163745f776974685f636f6e74726163745f7472616e73616374696f6e00030100000019437265617465436f6e74726163745472616e73616374696f6e0000000500000007616464726573730d0000000a62696e6465725f6a61720e010000000c636f6e74726163745f6a61720e01000000036162690e01000000037270630e01010000000d436f6e7472616374537461746500000000010000000b536563726574566172496400000001000000067261775f69640300000001010000000a696e697469616c697a65ffffffff0f000000000035"
          )).parseAbi();

  @AbiGenerated
  public record SignedTransaction(Signature signature, InnerPart innerPart) {
    private static SignedTransaction fromScValue(ScValueStruct structValue) {
      return new SignedTransaction(
        Signature.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("signature").signatureValue().bytes())),
        InnerPart.fromScValue(structValue.getFieldValue("inner_part").structValue())
      );
    }

    public static SignedTransaction deserialize(byte[] bytes) {
      var reader = new BigEndianReader(bytes, fileAbi.contract());
      var scValue = (ScValueStruct) reader.read(new NamedTypeRef(0));
      return SignedTransaction.fromScValue(scValue);
    }
  }

  @AbiGenerated
  public record InnerPart(CoreTransactionPart core, InteractWithContractTransaction transaction) {
    private static InnerPart fromScValue(ScValueStruct structValue) {
      return new InnerPart(
        CoreTransactionPart.fromScValue(structValue.getFieldValue("core").structValue()),
        InteractWithContractTransaction.fromScValue(structValue.getFieldValue("transaction").structValue())
      );
    }

  }

  @AbiGenerated
  public record CoreTransactionPart(long nonce, long validToTime, long cost) {
    private static CoreTransactionPart fromScValue(ScValueStruct structValue) {
      return new CoreTransactionPart(
        structValue.getFieldValue("nonce").i64Value(),
        structValue.getFieldValue("valid_to_time").i64Value(),
        structValue.getFieldValue("cost").i64Value()
      );
    }

  }

  @AbiGenerated
  public record InteractWithContractTransaction(BlockchainAddress contractId, byte[] payload) {
    private static InteractWithContractTransaction fromScValue(ScValueStruct structValue) {
      return new InteractWithContractTransaction(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("contract_id").addressValue().bytes())),
        structValue.getFieldValue("payload").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public record ExecutableEvent(String originShard, EventTransaction eventTransaction) {
    private static ExecutableEvent fromScValue(ScValueStruct structValue) {
      return new ExecutableEvent(
        structValue.getFieldValue("origin_shard").optionValue().valueOrNull(sc1 -> sc1.stringValue()),
        EventTransaction.fromScValue(structValue.getFieldValue("event_transaction").structValue())
      );
    }

    public static ExecutableEvent deserialize(byte[] bytes) {
      var reader = new BigEndianReader(bytes, fileAbi.contract());
      var scValue = (ScValueStruct) reader.read(new NamedTypeRef(4));
      return ExecutableEvent.fromScValue(scValue);
    }
  }

  @AbiGenerated
  public record EventTransaction(Hash hash, InnerEvent innerEvent, ShardRoute shardRoute, long committeeId, long governanceVersion, byte height, ReturnEnvelope returnEnvelope) {
    private static EventTransaction fromScValue(ScValueStruct structValue) {
      return new EventTransaction(
        Hash.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("hash").hashValue().bytes())),
        InnerEvent.fromScValue(structValue.getFieldValue("inner_event").enumValue()),
        ShardRoute.fromScValue(structValue.getFieldValue("shard_route").structValue()),
        structValue.getFieldValue("committee_id").i64Value(),
        structValue.getFieldValue("governance_version").i64Value(),
        structValue.getFieldValue("height").u8Value(),
        structValue.getFieldValue("return_envelope").optionValue().valueOrNull(sc2 -> ReturnEnvelope.fromScValue(sc2.structValue()))
      );
    }

  }

  @AbiGenerated
  public enum InnerEventD {
    TRANSACTION,
    CALLBACK,
    SYSTEM,
    SYNC,
  }

  @AbiGenerated
  public interface InnerEvent {
    InnerEventD discriminant();
    private static InnerEvent fromScValue(ScValueEnum enumValue) {
      var item = enumValue.item();
      return switch (item.name()) {
        case "Transaction" -> Transaction.fromScValue(item);
        case "Callback" -> Callback.fromScValue(item);
        case "System" -> System.fromScValue(item);
        case "Sync" -> Sync.fromScValue(item);
        default -> null;
      };
    }

    @AbiGenerated
    record Transaction(TransactionAndEventDeserializationGenerated.InnerTransaction innerTransaction) implements InnerEvent {
      private static Transaction fromScValue(ScValueStruct structValue) {
        return new Transaction(
                    TransactionAndEventDeserializationGenerated.InnerTransaction.fromScValue(structValue.getFieldValue("inner_transaction").structValue())
        );
      }

      @Override
      public InnerEventD discriminant() {
        return InnerEventD.TRANSACTION;
      }
    }

    @AbiGenerated
    record Callback(TransactionAndEventDeserializationGenerated.CallbackToContract callbackToContract) implements InnerEvent {
      private static Callback fromScValue(ScValueStruct structValue) {
        return new Callback(
                    TransactionAndEventDeserializationGenerated.CallbackToContract.fromScValue(structValue.getFieldValue("callback_to_contract").structValue())
        );
      }

      @Override
      public InnerEventD discriminant() {
        return InnerEventD.CALLBACK;
      }
    }

    @AbiGenerated
    record System(TransactionAndEventDeserializationGenerated.InnerSystemEvent innerSystemEvent) implements InnerEvent {
      private static System fromScValue(ScValueStruct structValue) {
        return new System(
                    TransactionAndEventDeserializationGenerated.InnerSystemEvent.fromScValue(structValue.getFieldValue("inner_system_event").enumValue())
        );
      }

      @Override
      public InnerEventD discriminant() {
        return InnerEventD.SYSTEM;
      }
    }

    @AbiGenerated
    record Sync(TransactionAndEventDeserializationGenerated.SyncEvent syncEvent) implements InnerEvent {
      private static Sync fromScValue(ScValueStruct structValue) {
        return new Sync(
                    TransactionAndEventDeserializationGenerated.SyncEvent.fromScValue(structValue.getFieldValue("sync_event").structValue())
        );
      }

      @Override
      public InnerEventD discriminant() {
        return InnerEventD.SYNC;
      }
    }

  }

  @AbiGenerated
  public record InnerTransaction(BlockchainAddress from, long cost, Transaction transaction) {
    private static InnerTransaction fromScValue(ScValueStruct structValue) {
      return new InnerTransaction(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("from").addressValue().bytes())),
        structValue.getFieldValue("cost").i64Value(),
        Transaction.fromScValue(structValue.getFieldValue("transaction").enumValue())
      );
    }

  }

  @AbiGenerated
  public record CallbackToContract(BlockchainAddress address, Hash callbackIdentifier, BlockchainAddress from, long cost, byte[] callbackRpc) {
    private static CallbackToContract fromScValue(ScValueStruct structValue) {
      return new CallbackToContract(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("address").addressValue().bytes())),
        Hash.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("callback_identifier").hashValue().bytes())),
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("from").addressValue().bytes())),
        structValue.getFieldValue("cost").i64Value(),
        structValue.getFieldValue("callback_rpc").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public enum InnerSystemEventD {
    CREATE_ACCOUNT,
    CHECK_EXISTENCE,
    SET_FEATURE,
    UPDATE_LOCAL_PLUGIN_STATE,
    UPDATE_GLOBAL_PLUGIN_STATE,
    UPDATE_PLUGIN,
    CALLBACK,
    CREATE_SHARD,
    REMOVE_SHARD,
    UPDATE_CONTEXT_FREE_PLUGIN_STATE,
    UPGRADE_SYSTEM_CONTRACT,
    REMOVE_CONTRACT,
  }

  @AbiGenerated
  public interface InnerSystemEvent {
    InnerSystemEventD discriminant();
    private static InnerSystemEvent fromScValue(ScValueEnum enumValue) {
      var item = enumValue.item();
      return switch (item.name()) {
        case "CreateAccount" -> CreateAccount.fromScValue(item);
        case "CheckExistence" -> CheckExistence.fromScValue(item);
        case "SetFeature" -> SetFeature.fromScValue(item);
        case "UpdateLocalPluginState" -> UpdateLocalPluginState.fromScValue(item);
        case "UpdateGlobalPluginState" -> UpdateGlobalPluginState.fromScValue(item);
        case "UpdatePlugin" -> UpdatePlugin.fromScValue(item);
        case "Callback" -> Callback.fromScValue(item);
        case "CreateShard" -> CreateShard.fromScValue(item);
        case "RemoveShard" -> RemoveShard.fromScValue(item);
        case "UpdateContextFreePluginState" -> UpdateContextFreePluginState.fromScValue(item);
        case "UpgradeSystemContract" -> UpgradeSystemContract.fromScValue(item);
        case "RemoveContract" -> RemoveContract.fromScValue(item);
        default -> null;
      };
    }

    @AbiGenerated
    record CreateAccount(TransactionAndEventDeserializationGenerated.CreateAccountEvent createAccountEvent) implements InnerSystemEvent {
      private static CreateAccount fromScValue(ScValueStruct structValue) {
        return new CreateAccount(
                    TransactionAndEventDeserializationGenerated.CreateAccountEvent.fromScValue(structValue.getFieldValue("create_account_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.CREATE_ACCOUNT;
      }
    }

    @AbiGenerated
    record CheckExistence(TransactionAndEventDeserializationGenerated.CheckExistenceEvent checkExistenceEvent) implements InnerSystemEvent {
      private static CheckExistence fromScValue(ScValueStruct structValue) {
        return new CheckExistence(
                    TransactionAndEventDeserializationGenerated.CheckExistenceEvent.fromScValue(structValue.getFieldValue("check_existence_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.CHECK_EXISTENCE;
      }
    }

    @AbiGenerated
    record SetFeature(TransactionAndEventDeserializationGenerated.SetFeatureEvent setFeatureEvent) implements InnerSystemEvent {
      private static SetFeature fromScValue(ScValueStruct structValue) {
        return new SetFeature(
                    TransactionAndEventDeserializationGenerated.SetFeatureEvent.fromScValue(structValue.getFieldValue("set_feature_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.SET_FEATURE;
      }
    }

    @AbiGenerated
    record UpdateLocalPluginState(TransactionAndEventDeserializationGenerated.UpdateLocalPluginStateEvent updateLocalPluginStateEvent) implements InnerSystemEvent {
      private static UpdateLocalPluginState fromScValue(ScValueStruct structValue) {
        return new UpdateLocalPluginState(
                    TransactionAndEventDeserializationGenerated.UpdateLocalPluginStateEvent.fromScValue(structValue.getFieldValue("update_local_plugin_state_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.UPDATE_LOCAL_PLUGIN_STATE;
      }
    }

    @AbiGenerated
    record UpdateGlobalPluginState(TransactionAndEventDeserializationGenerated.UpdateGlobalPluginStateEvent updateGlobalPluginStateEvent) implements InnerSystemEvent {
      private static UpdateGlobalPluginState fromScValue(ScValueStruct structValue) {
        return new UpdateGlobalPluginState(
                    TransactionAndEventDeserializationGenerated.UpdateGlobalPluginStateEvent.fromScValue(structValue.getFieldValue("update_global_plugin_state_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.UPDATE_GLOBAL_PLUGIN_STATE;
      }
    }

    @AbiGenerated
    record UpdatePlugin(TransactionAndEventDeserializationGenerated.UpdatePluginEvent updatePluginEvent) implements InnerSystemEvent {
      private static UpdatePlugin fromScValue(ScValueStruct structValue) {
        return new UpdatePlugin(
                    TransactionAndEventDeserializationGenerated.UpdatePluginEvent.fromScValue(structValue.getFieldValue("update_plugin_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.UPDATE_PLUGIN;
      }
    }

    @AbiGenerated
    record Callback(TransactionAndEventDeserializationGenerated.CallbackEvent callbackEvent) implements InnerSystemEvent {
      private static Callback fromScValue(ScValueStruct structValue) {
        return new Callback(
                    TransactionAndEventDeserializationGenerated.CallbackEvent.fromScValue(structValue.getFieldValue("callback_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.CALLBACK;
      }
    }

    @AbiGenerated
    record CreateShard(TransactionAndEventDeserializationGenerated.CreateShardEvent createShardEvent) implements InnerSystemEvent {
      private static CreateShard fromScValue(ScValueStruct structValue) {
        return new CreateShard(
                    TransactionAndEventDeserializationGenerated.CreateShardEvent.fromScValue(structValue.getFieldValue("create_shard_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.CREATE_SHARD;
      }
    }

    @AbiGenerated
    record RemoveShard(TransactionAndEventDeserializationGenerated.RemoveShardEvent removeShardEvent) implements InnerSystemEvent {
      private static RemoveShard fromScValue(ScValueStruct structValue) {
        return new RemoveShard(
                    TransactionAndEventDeserializationGenerated.RemoveShardEvent.fromScValue(structValue.getFieldValue("remove_shard_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.REMOVE_SHARD;
      }
    }

    @AbiGenerated
    record UpdateContextFreePluginState(TransactionAndEventDeserializationGenerated.UpdateContextFreePluginState updateContextFreePluginState) implements InnerSystemEvent {
      private static UpdateContextFreePluginState fromScValue(ScValueStruct structValue) {
        return new UpdateContextFreePluginState(
                    TransactionAndEventDeserializationGenerated.UpdateContextFreePluginState.fromScValue(structValue.getFieldValue("update_context_free_plugin_state").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.UPDATE_CONTEXT_FREE_PLUGIN_STATE;
      }
    }

    @AbiGenerated
    record UpgradeSystemContract(TransactionAndEventDeserializationGenerated.UpgradeSystemContractEvent upgradeSystemContractEvent) implements InnerSystemEvent {
      private static UpgradeSystemContract fromScValue(ScValueStruct structValue) {
        return new UpgradeSystemContract(
                    TransactionAndEventDeserializationGenerated.UpgradeSystemContractEvent.fromScValue(structValue.getFieldValue("upgrade_system_contract_event").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.UPGRADE_SYSTEM_CONTRACT;
      }
    }

    @AbiGenerated
    record RemoveContract(TransactionAndEventDeserializationGenerated.RemoveContract removeContract) implements InnerSystemEvent {
      private static RemoveContract fromScValue(ScValueStruct structValue) {
        return new RemoveContract(
                    TransactionAndEventDeserializationGenerated.RemoveContract.fromScValue(structValue.getFieldValue("remove_contract").structValue())
        );
      }

      @Override
      public InnerSystemEventD discriminant() {
        return InnerSystemEventD.REMOVE_CONTRACT;
      }
    }

  }

  @AbiGenerated
  public record CreateAccountEvent(BlockchainAddress toCreate) {
    private static CreateAccountEvent fromScValue(ScValueStruct structValue) {
      return new CreateAccountEvent(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("to_create").addressValue().bytes()))
      );
    }

  }

  @AbiGenerated
  public record CheckExistenceEvent(BlockchainAddress contractOrAccountAddress) {
    private static CheckExistenceEvent fromScValue(ScValueStruct structValue) {
      return new CheckExistenceEvent(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("contract_or_account_address").addressValue().bytes()))
      );
    }

  }

  @AbiGenerated
  public record SetFeatureEvent(String key, String value) {
    private static SetFeatureEvent fromScValue(ScValueStruct structValue) {
      return new SetFeatureEvent(
        structValue.getFieldValue("key").stringValue(),
        structValue.getFieldValue("value").optionValue().valueOrNull(sc3 -> sc3.stringValue())
      );
    }

  }

  @AbiGenerated
  public record UpdateLocalPluginStateEvent(ChainPluginType chainPluginType, LocalPluginStateUpdate update) {
    private static UpdateLocalPluginStateEvent fromScValue(ScValueStruct structValue) {
      return new UpdateLocalPluginStateEvent(
        ChainPluginType.fromScValue(structValue.getFieldValue("chain_plugin_type").enumValue()),
        LocalPluginStateUpdate.fromScValue(structValue.getFieldValue("update").structValue())
      );
    }

  }

  @AbiGenerated
  public record LocalPluginStateUpdate(BlockchainAddress context, byte[] rpc) {
    private static LocalPluginStateUpdate fromScValue(ScValueStruct structValue) {
      return new LocalPluginStateUpdate(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("context").addressValue().bytes())),
        structValue.getFieldValue("rpc").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public enum ChainPluginTypeD {
    ACCOUNT,
    CONSENSUS,
    ROUTING,
  }

  @AbiGenerated
  public interface ChainPluginType {
    ChainPluginTypeD discriminant();
    private static ChainPluginType fromScValue(ScValueEnum enumValue) {
      var item = enumValue.item();
      return switch (item.name()) {
        case "Account" -> Account.fromScValue(item);
        case "Consensus" -> Consensus.fromScValue(item);
        case "Routing" -> Routing.fromScValue(item);
        default -> null;
      };
    }

    @AbiGenerated
    record Account() implements ChainPluginType {
      private static Account fromScValue(ScValueStruct structValue) {
        return new Account(
                  );
      }

      @Override
      public ChainPluginTypeD discriminant() {
        return ChainPluginTypeD.ACCOUNT;
      }
    }

    @AbiGenerated
    record Consensus() implements ChainPluginType {
      private static Consensus fromScValue(ScValueStruct structValue) {
        return new Consensus(
                  );
      }

      @Override
      public ChainPluginTypeD discriminant() {
        return ChainPluginTypeD.CONSENSUS;
      }
    }

    @AbiGenerated
    record Routing() implements ChainPluginType {
      private static Routing fromScValue(ScValueStruct structValue) {
        return new Routing(
                  );
      }

      @Override
      public ChainPluginTypeD discriminant() {
        return ChainPluginTypeD.ROUTING;
      }
    }

  }

  @AbiGenerated
  public record UpdateGlobalPluginStateEvent(ChainPluginType chainPluginType, GlobalPluginStateUpdate update) {
    private static UpdateGlobalPluginStateEvent fromScValue(ScValueStruct structValue) {
      return new UpdateGlobalPluginStateEvent(
        ChainPluginType.fromScValue(structValue.getFieldValue("chain_plugin_type").enumValue()),
        GlobalPluginStateUpdate.fromScValue(structValue.getFieldValue("update").structValue())
      );
    }

  }

  @AbiGenerated
  public record GlobalPluginStateUpdate(byte[] rpc) {
    private static GlobalPluginStateUpdate fromScValue(ScValueStruct structValue) {
      return new GlobalPluginStateUpdate(
        structValue.getFieldValue("rpc").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public record UpdatePluginEvent(ChainPluginType chainPluginType, byte[] jar, byte[] invocation) {
    private static UpdatePluginEvent fromScValue(ScValueStruct structValue) {
      return new UpdatePluginEvent(
        ChainPluginType.fromScValue(structValue.getFieldValue("chain_plugin_type").enumValue()),
        structValue.getFieldValue("jar").optionValue().valueOrNull(sc4 -> sc4.vecU8Value()),
        structValue.getFieldValue("invocation").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public record CallbackEvent(ReturnEnvelope returnEnvelope, Hash completedTransaction, boolean success, byte[] returnValue) {
    private static CallbackEvent fromScValue(ScValueStruct structValue) {
      return new CallbackEvent(
        ReturnEnvelope.fromScValue(structValue.getFieldValue("return_envelope").structValue()),
        Hash.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("completed_transaction").hashValue().bytes())),
        structValue.getFieldValue("success").boolValue(),
        structValue.getFieldValue("return_value").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public record CreateShardEvent(String shardId) {
    private static CreateShardEvent fromScValue(ScValueStruct structValue) {
      return new CreateShardEvent(
        structValue.getFieldValue("shard_id").stringValue()
      );
    }

  }

  @AbiGenerated
  public record RemoveShardEvent(String shardId) {
    private static RemoveShardEvent fromScValue(ScValueStruct structValue) {
      return new RemoveShardEvent(
        structValue.getFieldValue("shard_id").stringValue()
      );
    }

  }

  @AbiGenerated
  public record UpdateContextFreePluginState(ChainPluginType chainPluginType, byte[] rpc) {
    private static UpdateContextFreePluginState fromScValue(ScValueStruct structValue) {
      return new UpdateContextFreePluginState(
        ChainPluginType.fromScValue(structValue.getFieldValue("chain_plugin_type").enumValue()),
        structValue.getFieldValue("rpc").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public record UpgradeSystemContractEvent(byte[] contractJar, byte[] binderJar, byte[] abi, byte[] rpc, BlockchainAddress contractAddress) {
    private static UpgradeSystemContractEvent fromScValue(ScValueStruct structValue) {
      return new UpgradeSystemContractEvent(
        structValue.getFieldValue("contract_jar").vecU8Value(),
        structValue.getFieldValue("binder_jar").vecU8Value(),
        structValue.getFieldValue("abi").vecU8Value(),
        structValue.getFieldValue("rpc").vecU8Value(),
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("contract_address").addressValue().bytes()))
      );
    }

  }

  @AbiGenerated
  public record RemoveContract(BlockchainAddress contract) {
    private static RemoveContract fromScValue(ScValueStruct structValue) {
      return new RemoveContract(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("contract").addressValue().bytes()))
      );
    }

  }

  @AbiGenerated
  public record SyncEvent(List<AccountTransfer> accounts, List<ContractTransfer> contracts, byte[] stateStorage) {
    private static SyncEvent fromScValue(ScValueStruct structValue) {
      return new SyncEvent(
        structValue.getFieldValue("accounts").vecValue().values().stream().map(sc5 -> AccountTransfer.fromScValue(sc5.structValue())).toList(),
        structValue.getFieldValue("contracts").vecValue().values().stream().map(sc6 -> ContractTransfer.fromScValue(sc6.structValue())).toList(),
        structValue.getFieldValue("state_storage").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public record AccountTransfer(BlockchainAddress address, long nonce) {
    private static AccountTransfer fromScValue(ScValueStruct structValue) {
      return new AccountTransfer(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("address").addressValue().bytes())),
        structValue.getFieldValue("nonce").i64Value()
      );
    }

  }

  @AbiGenerated
  public record ContractTransfer(BlockchainAddress address, Hash contractStateHash, Hash pluginStateHash) {
    private static ContractTransfer fromScValue(ScValueStruct structValue) {
      return new ContractTransfer(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("address").addressValue().bytes())),
        Hash.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("contract_state_hash").hashValue().bytes())),
        Hash.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("plugin_state_hash").hashValue().bytes()))
      );
    }

  }

  @AbiGenerated
  public record ShardRoute(String targetShard, long nonce) {
    private static ShardRoute fromScValue(ScValueStruct structValue) {
      return new ShardRoute(
        structValue.getFieldValue("target_shard").optionValue().valueOrNull(sc7 -> sc7.stringValue()),
        structValue.getFieldValue("nonce").i64Value()
      );
    }

  }

  @AbiGenerated
  public record ReturnEnvelope(BlockchainAddress contract) {
    private static ReturnEnvelope fromScValue(ScValueStruct structValue) {
      return new ReturnEnvelope(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("contract").addressValue().bytes()))
      );
    }

  }

  @AbiGenerated
  public enum TransactionD {
    DEPLOY_CONTRACT,
    INTERACT_CONTRACT,
  }

  @AbiGenerated
  public interface Transaction {
    TransactionD discriminant();
    private static Transaction fromScValue(ScValueEnum enumValue) {
      var item = enumValue.item();
      return switch (item.name()) {
        case "DeployContract" -> DeployContract.fromScValue(item);
        case "InteractContract" -> InteractContract.fromScValue(item);
        default -> null;
      };
    }

    @AbiGenerated
    record DeployContract(TransactionAndEventDeserializationGenerated.CreateContractTransaction createContractTransaction) implements Transaction {
      private static DeployContract fromScValue(ScValueStruct structValue) {
        return new DeployContract(
                    TransactionAndEventDeserializationGenerated.CreateContractTransaction.fromScValue(structValue.getFieldValue("create_contract_transaction").structValue())
        );
      }

      @Override
      public TransactionD discriminant() {
        return TransactionD.DEPLOY_CONTRACT;
      }
    }

    @AbiGenerated
    record InteractContract(TransactionAndEventDeserializationGenerated.InteractWithContractTransaction interactWithContractTransaction) implements Transaction {
      private static InteractContract fromScValue(ScValueStruct structValue) {
        return new InteractContract(
                    TransactionAndEventDeserializationGenerated.InteractWithContractTransaction.fromScValue(structValue.getFieldValue("interact_with_contract_transaction").structValue())
        );
      }

      @Override
      public TransactionD discriminant() {
        return TransactionD.INTERACT_CONTRACT;
      }
    }

  }

  @AbiGenerated
  public record CreateContractTransaction(BlockchainAddress address, byte[] binderJar, byte[] contractJar, byte[] abi, byte[] rpc) {
    private static CreateContractTransaction fromScValue(ScValueStruct structValue) {
      return new CreateContractTransaction(
        BlockchainAddress.read(SafeDataInputStream.createFromBytes(structValue.getFieldValue("address").addressValue().bytes())),
        structValue.getFieldValue("binder_jar").vecU8Value(),
        structValue.getFieldValue("contract_jar").vecU8Value(),
        structValue.getFieldValue("abi").vecU8Value(),
        structValue.getFieldValue("rpc").vecU8Value()
      );
    }

  }

  @AbiGenerated
  public record ContractState() {
    private static ContractState fromScValue(ScValueStruct structValue) {
      return new ContractState(
      );
    }

    public static ContractState deserialize(StateBytes state) {
      var structValue = new StateReader(state.state(), fileAbi.contract(), state.avlTrees()).readState();
      return ContractState.fromScValue(structValue);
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

  public static byte[] initialize() {
    FnRpcBuilder fnBuilder = new FnRpcBuilder("initialize", fileAbi.contract());
    return fnBuilder.getBytes();
  }

}