package bankapp.model;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BankConcurrencyTest {

    @Test
    void creatingBanksConcurrently_canProduceDuplicateIds() throws InterruptedException {
        int threadCount = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CopyOnWriteArrayList<Integer> createdIds = new CopyOnWriteArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            int index = i;
            executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                Bank bank = Bank.builder()
                        .name("Bank " + index)
                        .bankCode("CODE" + index)
                        .build();
                createdIds.add(bank.getId());
            });
        }

        readyLatch.await();
        startLatch.countDown();

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        Set<Integer> uniqueIds = createdIds.stream().collect(Collectors.toSet());
        assertEquals(createdIds.size(),uniqueIds.size());

    }
}