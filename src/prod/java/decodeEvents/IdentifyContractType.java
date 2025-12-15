package decodeEvents;

import java.util.Base64;
import java.util.List;
import java.util.Objects;

import com.partisiablockchain.language.abimodel.model.ArgumentAbi;
import com.partisiablockchain.language.abimodel.model.ContractAbi;
import com.partisiablockchain.language.abimodel.model.FieldAbi;
import com.partisiablockchain.language.abimodel.model.FileAbi;
import com.partisiablockchain.language.abimodel.model.ContractInvocation;
import com.partisiablockchain.language.abimodel.parser.AbiParser;
import db.DynamoDb;

public class IdentifyContractType {
    public boolean isValidNFTContract(List<ContractInvocation> functions, String version) {
        boolean hasTransferFrom = false;
        boolean hasApprove = false;
        boolean hasMint = false;
        boolean hasSetApprovalForAll = false;

        for (ContractInvocation function : functions) {
            if (function.name().equals("transfer_from") && matchesArguments(function.arguments(), "Address", "Address", "u128")) {
                hasTransferFrom = true;
            }

            if (function.name().equals("approve") && matchesArguments(function.arguments(), "Option", "u128")) {
                hasApprove = true;
            }

            if (Objects.equals(version, "V1")) {
                if (function.name().equals("mint") && matchesArguments(function.arguments(), "Address", "u128", "SizedByteArray")) {
                    hasMint = true;
                }
            } else if (Objects.equals(version, "V2")) {
                if (function.name().equals("mint") && matchesArguments(function.arguments(), "Address", "u128", "String")) {
                    hasMint = true;
                }
            }


            if (function.name().equals("burn") && matchesArguments(function.arguments(), "Option", "u128")) {
                hasApprove = true;
            }

            // Checking 'set_approval_for_all' function
            if (function.name().equals("set_approval_for_all") && matchesArguments(function.arguments(), "Address", "bool")) {
                hasSetApprovalForAll = true;
            }
        }

        return hasTransferFrom && hasApprove && hasSetApprovalForAll && hasMint;
    }

    public boolean isValidMPC20Token(ContractAbi contractAbi, String version) {
        boolean hasTransfer = false;
        boolean hasTransferFrom = false;
        boolean hasApprove = false;
        List<ContractInvocation> functions = contractAbi.contractInvocations();

        for (ContractInvocation function : functions) {
            // Checking 'transfer' function
            if (function.name().equals("transfer") && matchesArguments(function.arguments(), "Address", "u128")) {
                hasTransfer = true;
            }

            // Checking 'transfer_from' function
            if (function.name().equals("transfer_from") && matchesArguments(function.arguments(), "Address", "Address", "u128")) {
                hasTransferFrom = true;
            }

            // Checking 'approve' function
            if (function.name().equals("approve") && matchesArguments(function.arguments(), "Address", "u128")) {
                hasApprove = true;
            }
        }

        boolean mpc20 = hasTransfer && hasTransferFrom && hasApprove;
        if (mpc20) {
            FieldAbi bal = contractAbi.getStateStruct().getFieldByName("balances");

            // For liquid staking contracts, balances might be nested inside liquid_token_state
            // Accept contracts with MPC20 functions even if balances field structure is different
            if (bal == null) {
                // Check if this is a liquid staking contract with nested token state
                FieldAbi liquidTokenState = contractAbi.getStateStruct().getFieldByName("liquid_token_state");
                if (liquidTokenState != null) {
                    // Assume it's a TokenV2 if it has the MPC20 interface and liquid_token_state field
                    if (Objects.equals(version, "V2")) {
                        return true;
                    }
                }
                return false;
            }
            String balances = bal.type().getClass().toString();

            if (Objects.equals(version, "V2")) {
                return balances.equals("class com.partisiablockchain.language.abimodel.model.AvlTreeMapTypeSpec");
            } else if (version.equals("V1")) {
                return balances.equals("class com.partisiablockchain.language.abimodel.model.MapTypeSpec");
            }
        }
        return false;
    }

    private boolean matchesArguments(List<ArgumentAbi> arguments, String... expectedTypes) {
        if (arguments.size() != expectedTypes.length) {
            return false;
        }

        for (int i = 0; i < arguments.size(); i++) {
            ArgumentAbi argument = arguments.get(i);
            // Simplified type checking, assuming typeIndex can directly map to a simplified type name
            String expectedType = expectedTypes[i];
            String name = argument.type().typeIndex().name();
            if (!name.equals(expectedType)) {
                return false;
            }
        }

        return true;
    }

    public ContractType getContractType(BlockchainUtils.DecodedContract decodedContract, DynamoDb dynamoDb) {
        String contractAddress = decodedContract.contractAddress().writeAsString();
        if (contractAddress.equals("014a6d0fd09fe2e6853a76caedcb46646ab7ee69d6") || contractAddress.equals("01e0dbf1ce62c4ebd76fa8aa81f3630e0e84001206") ||
                contractAddress.equals("0137f4da8ad6a9a5305383953d4b3a9c7859c08bea") || contractAddress.equals("01d9f82e98a22b319aa371e752f3e0d85bd96c9545") ||
                contractAddress.equals("011150c3a2779309ff52e86c139ff58265a93fafd4")) {
            return ContractType.BOYC;
        }


        String contractTypeStr = dynamoDb.getContractType(contractAddress);
        // Re-evaluate contracts cached as NonTargeted to check if they match new logic (e.g., liquid staking tokens)
        if (contractTypeStr != null && !contractTypeStr.isEmpty() && !contractTypeStr.equals("NonTargeted")) {
            return ContractType.valueOf(contractTypeStr);
        }

        FileAbi fileAbi;
        Boolean newContract = decodedContract.isNewContract();
        if (newContract && decodedContract.payload() != null && !decodedContract.payload().isEmpty()) {
            fileAbi = new AbiParser(Base64.getDecoder().decode(decodedContract.payload())).parseAbi();
        } else {
            String abi = BlockchainUtils.getAbi(contractAddress).abi();
            if (abi == null || abi.isEmpty()) {
                System.out.println("Abi not found for contract: " + contractAddress);
                throw new RuntimeException("Failed to get abi " + contractAddress);
            }

            fileAbi = new AbiParser(Base64.getDecoder().decode(abi)).parseAbi();
        }

        ContractType contractType = ContractType.NonTargeted;
        if (isValidMPC20Token(fileAbi.contract(), "V1")) {
            contractType = ContractType.TokenV1;
        } else if (isValidMPC20Token(fileAbi.contract(), "V2")) {
            contractType = ContractType.TokenV2;
        } else if (isValidNFTContract(fileAbi.contract().contractInvocations(), "V1")) {
            contractType = ContractType.NftV1;
        } else if (isValidNFTContract(fileAbi.contract().contractInvocations(), "V2")) {
            contractType = ContractType.NftV2;
        }

        boolean storedInDynamo = dynamoDb.putContractType(contractAddress, contractType.toString());
        if (!storedInDynamo) {
            System.out.println("Failed to store contract type in dynamo: " + contractAddress);
        }
        return contractType;
    }
}
