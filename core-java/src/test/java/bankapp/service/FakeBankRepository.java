package bankapp.service;

import bankapp.model.Bank;
import bankapp.repository.BankRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeBankRepository implements BankRepository {

    private final Map<Integer, Bank> banks = new HashMap<>();

    public void addBank(Bank bank) {
        banks.put(bank.getId(), bank);
    }

    @Override
    public Bank save(Bank bank) {
        banks.put(bank.getId(), bank);
        return bank;
    }

    @Override
    public Optional<Bank> findById(Integer id) {
        return Optional.ofNullable(banks.get(id));
    }

    @Override
    public Optional<Bank> findByBankCode(String bankCode) {
        return banks.values().stream()
                .filter(b -> b.getBankCode().equals(bankCode))
                .findFirst();
    }

    @Override
    public List<Bank> findAll() {
        return new ArrayList<>(banks.values());
    }

    @Override
    public Bank update(Bank bank) {
        banks.put(bank.getId(), bank);
        return bank;
    }

    @Override
    public void deleteById(Integer id) {
        banks.remove(id);
    }
}