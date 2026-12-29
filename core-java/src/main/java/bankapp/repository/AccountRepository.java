package bankapp.repository;

import bankapp.model.Account;

import java.util.List;

public interface AccountRepository extends CrudRepository<Account, Integer> {

    Account save(Account account, int bankId);

    List<Account> findByBankId(int bankId);

    List<Account> findAll(int limit, int offset);

    int countByBankId(int bankId);
}