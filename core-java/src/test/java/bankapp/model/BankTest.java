package bankapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankTest {

    @Test
    void builder_createsNewBankWithGeneratedId() {
        Bank bank = Bank.builder()
                .name("Test Bank")
                .bankCode("TB01")
                .build();

        assertEquals("Test Bank", bank.getName());
        assertEquals("TB01", bank.getBankCode());
    }

    @Test
    void builder_reconstructsExistingBankWithGivenId() {
        Bank bank = Bank.builder()
                .id(7)
                .name("Existing Bank")
                .bankCode("EB01")
                .build();

        assertEquals(7, bank.getId());
        assertEquals("Existing Bank", bank.getName());
    }

    @Test
    void builder_throwsWhenNameMissing() {
        assertThrows(IllegalStateException.class, () ->
                Bank.builder().bankCode("TB01").build());
    }

    @Test
    void builder_throwsWhenBankCodeMissing() {
        assertThrows(IllegalStateException.class, () ->
                Bank.builder().name("Test Bank").build());
    }
}