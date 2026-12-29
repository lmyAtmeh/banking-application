package bankapp.repository;

import bankapp.model.Account;
import bankapp.model.AccountType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FileAccountRepositoryTest {

    @TempDir
    Path tempDir;

    private String testFilePath() {
        return tempDir.resolve("accounts.json").toString();
    }

    @Test
    void save_persistsAccountAndReturnsIt() {
        FileAccountRepository repo = new FileAccountRepository(testFilePath());
        Account account = Account.builder()
                .holderName("Ahmad")
                .type(AccountType.SAVINGS)
                .balance(500.0)
                .bankId(1)
                .build();

        Account saved = repo.save(account, 1);

        assertNotNull(saved.getAccountNumber());
        assertEquals("Ahmad", saved.getHolderName());
        assertTrue(tempDir.resolve("accounts.json").toFile().exists());
    }

    @Test
    void findById_returnsSavedAccount() {
        FileAccountRepository repo = new FileAccountRepository(testFilePath());
        Account account = Account.builder()
                .holderName("Ahmad")
                .type(AccountType.SAVINGS)
                .balance(500.0)
                .bankId(1)
                .build();
        Account saved = repo.save(account, 1);

        Optional<Account> found = repo.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Ahmad", found.get().getHolderName());
    }

    @Test
    void findById_returnsEmptyWhenNotFound() {
        FileAccountRepository repo = new FileAccountRepository(testFilePath());

        Optional<Account> found = repo.findById(999);

        assertTrue(found.isEmpty());
    }

    @Test
    void findByBankId_returnsOnlyMatchingAccounts() {
        FileAccountRepository repo = new FileAccountRepository(testFilePath());
        repo.save(Account.builder().holderName("Ahmad").type(AccountType.SAVINGS).balance(500.0).bankId(1).build(), 1);
        repo.save(Account.builder().holderName("Sara").type(AccountType.CHECKING).balance(300.0).bankId(2).build(), 2);

        List<Account> bank1Accounts = repo.findByBankId(1);

        assertEquals(1, bank1Accounts.size());
        assertEquals("Ahmad", bank1Accounts.get(0).getHolderName());
    }

    @Test
    void findAll_respectsLimitAndOffset() {
        FileAccountRepository repo = new FileAccountRepository(testFilePath());
        repo.save(Account.builder().holderName("Ahmad").type(AccountType.SAVINGS).balance(100.0).bankId(1).build(), 1);
        repo.save(Account.builder().holderName("Sara").type(AccountType.CHECKING).balance(200.0).bankId(1).build(), 1);
        repo.save(Account.builder().holderName("Omar").type(AccountType.SAVINGS).balance(300.0).bankId(1).build(), 1);

        List<Account> page = repo.findAll(2, 1);

        assertEquals(2, page.size());
        assertEquals("Sara", page.get(0).getHolderName());
        assertEquals("Omar", page.get(1).getHolderName());
    }

    @Test
    void update_changesAccountFields() {
        FileAccountRepository repo = new FileAccountRepository(testFilePath());
        Account saved = repo.save(
                Account.builder().holderName("Ahmad").type(AccountType.SAVINGS).balance(500.0).bankId(1).build(), 1);

        Account updated = Account.builder()
                .id(saved.getId())
                .accountNumber(saved.getAccountNumber())
                .holderName("Ahmad")
                .type(AccountType.SAVINGS)
                .balance(750.0)
                .bankId(1)
                .build();
        Account result = repo.update(updated);

        assertEquals(750.0, result.getBalance());
        assertEquals(750.0, repo.findById(saved.getId()).get().getBalance());
    }

    @Test
    void deleteById_removesAccount() {
        FileAccountRepository repo = new FileAccountRepository(testFilePath());
        Account saved = repo.save(
                Account.builder().holderName("Ahmad").type(AccountType.SAVINGS).balance(500.0).bankId(1).build(), 1);

        repo.deleteById(saved.getId());

        assertTrue(repo.findById(saved.getId()).isEmpty());
    }

    @Test
    void countByBankId_returnsCorrectCount() {
        FileAccountRepository repo = new FileAccountRepository(testFilePath());
        repo.save(Account.builder().holderName("Ahmad").type(AccountType.SAVINGS).balance(100.0).bankId(1).build(), 1);
        repo.save(Account.builder().holderName("Sara").type(AccountType.CHECKING).balance(200.0).bankId(1).build(), 1);
        repo.save(Account.builder().holderName("Omar").type(AccountType.SAVINGS).balance(300.0).bankId(2).build(), 2);

        assertEquals(2, repo.countByBankId(1));
        assertEquals(1, repo.countByBankId(2));
    }

    @Test
    void dataSurvivesAcrossRepositoryInstances() {
        String path = testFilePath();
        FileAccountRepository repo1 = new FileAccountRepository(path);
        Account saved = repo1.save(
                Account.builder().holderName("Ahmad").type(AccountType.SAVINGS).balance(500.0).bankId(1).build(), 1);

        FileAccountRepository repo2 = new FileAccountRepository(path);
        Optional<Account> found = repo2.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Ahmad", found.get().getHolderName());
        assertEquals(500.0, found.get().getBalance());
    }

    @Test
    void constructor_doesNotFailWhenFileDoesNotExistYet() {
        FileAccountRepository repo = new FileAccountRepository(tempDir.resolve("nonexistent.json").toString());

        assertTrue(repo.findAll(10, 0).isEmpty());
    }
}