package bankapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountTest {

    @Test
    void builder_createsNewAccountWithGeneratedIdAndAccountNumber() {
        Account account = Account.builder()
                .holderName("Ahmad")
                .type(AccountType.SAVINGS)
                .balance(500.0)
                .bankId(1)
                .build();

        assertNotNull(account.getAccountNumber());
        assertTrue(account.getAccountNumber().startsWith("ACC-"));
        assertEquals("Ahmad", account.getHolderName());
        assertEquals(AccountType.SAVINGS, account.getType());
        assertEquals(500.0, account.getBalance());
        assertEquals(1, account.getBankId());
    }

    @Test
    void builder_reconstructsExistingAccountWithGivenIdAndAccountNumber() {
        Account account = Account.builder()
                .id(42)
                .accountNumber("ACC-DEADBEEF")
                .holderName("Layla")
                .type(AccountType.CHECKING)
                .balance(1000.0)
                .bankId(2)
                .build();

        assertEquals(42, account.getId());
        assertEquals("ACC-DEADBEEF", account.getAccountNumber());
    }

    @Test
    void builder_throwsWhenHolderNameMissing() {
        assertThrows(IllegalStateException.class, () ->
                Account.builder()
                        .type(AccountType.SAVINGS)
                        .balance(100.0)
                        .bankId(1)
                        .build());
    }

    @Test
    void builder_throwsWhenTypeMissing() {
        assertThrows(IllegalStateException.class, () ->
                Account.builder()
                        .holderName("Ahmad")
                        .balance(100.0)
                        .bankId(1)
                        .build());
    }

    @Test
    void builder_throwsWhenOnlyIdSetWithoutAccountNumber() {
        assertThrows(IllegalStateException.class, () ->
                Account.builder()
                        .id(5)
                        .holderName("Ahmad")
                        .type(AccountType.SAVINGS)
                        .balance(100.0)
                        .bankId(1)
                        .build());
    }
}