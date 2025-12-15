//package decodeEvents.tokenv2;
//
//import com.partisiablockchain.BlockchainAddress;
//import com.partisiablockchain.client.BlockchainClient;
//import com.partisiablockchain.dto.ContractState;
//import com.partisiablockchain.language.abiclient.state.StateReader;
//import com.partisiablockchain.language.abiclient.value.ScValue;
//import com.partisiablockchain.language.abiclient.value.ScValueAvlTreeMap;
//import com.partisiablockchain.language.abiclient.value.ScValueStruct;
//import com.partisiablockchain.language.abimodel.parser.AbiParser;
//import com.secata.stream.SafeDataInputStream;
//import com.secata.tools.coverage.ExceptionConverter;
//import org.junit.Test;
//
//import java.math.BigInteger;
//import java.util.HashMap;
//import java.util.LinkedHashMap;
//import java.util.Map;
//
//public class TokenV2ContractDecoderTest {
//    @Test
//    public void name() {
////        final BlockchainClient blockchainClient =
////                BlockchainClient.create("http://34.145.182.185:8080", 3);
////        String contractAddress = "0232a9ab8bc716c74f4efd7cd065895892142cb931";
////
////        gotTokenV2Balance(blockchainClient, contractAddress);
//        gotNftV1Balance("02b0952f5f051bc11f1e0f5fac2e421333e551a5cd");
//
//    }
//
//    private static void gotTokenV1Balance(BlockchainClient blockchainClient, String contractAddress) {
//        Map<String, BigInteger> bal = new HashMap<>();
//        ContractState contractState =
//                blockchainClient.getContractState(BlockchainAddress.fromString(contractAddress), BlockchainClient.StateOutput.BINARY);
//        byte[] stateBytes =
//                ExceptionConverter.call(() -> contractState.serializedContract().binaryValue());
//
//
//        ScValueStruct scValueStruct =
//                new StateReader(stateBytes, new AbiParser(contractState.abi()).parseAbi().contract())
//                        .readState();
//        LinkedHashMap<ScValue, ScValue> balancesTreeId = scValueStruct.getFieldValue("balances").mapValue().map();
//
//        for (Map.Entry<ScValue, ScValue> entry : balancesTreeId.entrySet()) {
//            BlockchainAddress x = SafeDataInputStream.readFully(entry.getKey().addressValue().bytes(), BlockchainAddress::read);
//            bal.put(x.writeAsString(), entry.getValue().u128Value());
//        }
//    }
//
//    private static void gotTokenV2Balance(BlockchainClient blockchainClient, String contractAddress) {
//        Map<String, BigInteger> bal = new HashMap<>();
//        ContractState contractState =
//                blockchainClient.getContractState(BlockchainAddress.fromString(contractAddress), BlockchainClient.StateOutput.BINARY);
//        byte[] stateBytes =
//                ExceptionConverter.call(() -> contractState.serializedContract().binaryValue());
//
//
//        ScValueStruct scValueStruct =
//                new StateReader(stateBytes, new AbiParser(contractState.abi()).parseAbi().contract())
//                        .readState();
//        ScValueAvlTreeMap balancesTreeId = scValueStruct.getFieldValue("balances").avlTreeMapValue();
//        System.out.printf("balances tree id: %d%n", balancesTreeId);
//
//    }
//
//    private static void gotNftV1Balance(String contractAddress) {
//        BlockchainClient blockchainClient = BlockchainClient.create("http://34.145.182.185:8080", 3);
//        Map<String, String> bal = new HashMap<>();
//        ContractState contractState =
//                blockchainClient.getContractState(BlockchainAddress.fromString(contractAddress), BlockchainClient.StateOutput.BINARY);
//        byte[] stateBytes =
//                ExceptionConverter.call(() -> contractState.serializedContract().binaryValue());
//
//
//        ScValueStruct scValueStruct =
//                new StateReader(stateBytes, new AbiParser(contractState.abi()).parseAbi().contract())
//                        .readState();
//        LinkedHashMap<ScValue, ScValue> balancesTreeId = scValueStruct.getFieldValue("owners").mapValue().map();
//
//        for (Map.Entry<ScValue, ScValue> entry : balancesTreeId.entrySet()) {
//            BlockchainAddress x = SafeDataInputStream.readFully(entry.getValue().addressValue().bytes(), BlockchainAddress::read);
//            bal.put(entry.getKey().u128Value().toString(), x.writeAsString());
//        }
//    }
//}