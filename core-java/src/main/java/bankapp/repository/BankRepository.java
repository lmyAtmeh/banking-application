package bankapp.repository;

import bankapp.model.Bank;

import java.util.List;
import java.util.Optional;

public interface BankRepository extends CrudRepository<Bank, Integer> {

    Bank save(Bank bank);

    Optional<Bank> findByBankCode(String bankCode);

    List<Bank> findAll();
}