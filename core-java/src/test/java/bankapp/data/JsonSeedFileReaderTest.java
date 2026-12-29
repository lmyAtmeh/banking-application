package bankapp.data;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonSeedFileReaderTest {

    @Test
    void read_parsesValidJsonIntoBankSeedData() {
        JsonSeedFileReader reader = new JsonSeedFileReader();

        List<BankSeedData> banks = reader.read("test-seed-data.json");

        assertEquals(2, banks.size());

        BankSeedData bankOne = banks.get(0);
        assertEquals("Test Bank One", bankOne.name());
        assertEquals("TB01", bankOne.bankCode());
        assertEquals(2, bankOne.accounts().size());
        assertEquals("Ahmad", bankOne.accounts().get(0).holderName());
        assertEquals("SAVINGS", bankOne.accounts().get(0).type());
        assertEquals(500.0, bankOne.accounts().get(0).balance());

        BankSeedData bankTwo = banks.get(1);
        assertEquals("Test Bank Two", bankTwo.name());
        assertTrue(bankTwo.accounts().isEmpty());
    }

    @Test
    void read_returnsEmptyListWhenResourceMissing() {
        JsonSeedFileReader reader = new JsonSeedFileReader();

        List<BankSeedData> banks = reader.read("does-not-exist.json");

        assertTrue(banks.isEmpty());
    }
}
