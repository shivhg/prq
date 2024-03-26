package decodeEvents;

import com.secata.tools.coverage.ExceptionConverter;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Objects;

class BlockchainUtilsTest {

    @Test
    void decodeEventPayload() {
        BlockchainUtils.decodeEventPayload("AXRxgt0RvgwtJ+58I7a3avzvTs8nnokmTnz2wA9DVEjpfLqMiJGx0tYDB3g+eQvxhiv2Hdr+Ft7b8RljNJS0ri8AAAAAAAAABgAAAY5gjxOdAAAAAAAAIxkCsJUvXwUbwR8eD1+sLkITM+VRpc0AAABUAQBcexHF5sj/5H/Ui6mEoGHaU6y57AAAAAAAAAAAAAAAAAADlTZRbVM4WG42dzlDQzlHRDdyaWFZU0JNUUJNdUhuckZjRjRSWllXdkhYazlQajg4", false);

    }

    @Test
    void name() {
        BlockchainUtils.boycContractDecode("AQAAAAZTaGFyZDFN6vq7YVbO5OCo9jV/WK5JPO66Mcr5p4pFYV0vqV57DgAAiMKJldTAsXKFKTDqEdomUIRf82cAAAAAAAA6rAEB2fgumKIrMZqjcedS8+DYW9lslUUAAAAmAQBBGA9C4qNXhiem8uXGpMLy3QFIHAAAAAAAAAAAA0ExbQqosAABAAAABlNoYXJkMQAAAAAANT76AAAAAAAAABAAAAAAAAAnSwEA", "decodedContract.contractAddress().writeAsString()", null);
    }

    @Test
    void getDecimal() {
        BlockchainUtils.gotTokenV1BalanceAll("021b0737c5cc6f18abade8bfb8f5685a6651b4b981");


    }
}
