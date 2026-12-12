package com.dcossua.ledger.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.dcossua.ledger.domain.exception.InsufficientFundsException;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

class ConcurrentTransferTest extends IntegrationTestBase {

    private static final int ATTEMPTS = 20;

    @Test
    void concurrentTransfersNeverCreateOrLoseMoney() {
        Long ana = openAccountWith("100");
        Long luis = openAccountWith("0");

        // 20 transfers of 10 EUR at the same time, but Ana only has 100 EUR
        List<Throwable> errors = runAtTheSameTime(ATTEMPTS, attempt ->
                transferService.transfer(ana, luis, new BigDecimal("10"), "EUR", newKey()));

        // The only acceptable failures: someone else changed the account first,
        // or there was no money left
        assertThat(errors).allSatisfy(error -> assertThat(error).isInstanceOfAny(
                OptimisticLockingFailureException.class, InsufficientFundsException.class));

        long successes = ATTEMPTS - errors.size();
        BigDecimal moved = BigDecimal.TEN.multiply(BigDecimal.valueOf(successes));

        assertThat(successes).isPositive();
        assertThat(balanceOf(ana)).isNotNegative();
        assertThat(balanceOf(ana)).isEqualByComparingTo(new BigDecimal("100").subtract(moved));
        assertThat(balanceOf(ana).add(balanceOf(luis))).isEqualByComparingTo("100");
        assertThat(transactionsOf(ana)).isEqualTo(successes);
    }

    @Test
    void concurrentRetriesWithTheSameKeyMoveMoneyOnlyOnce() {
        Long ana = openAccountWith("100");
        Long luis = openAccountWith("0");
        String key = newKey();

        // The same request arrives 10 times at once, as if a client retried too fast
        List<Throwable> errors = runAtTheSameTime(10, attempt ->
                transferService.transfer(ana, luis, new BigDecimal("10"), "EUR", key));

        assertThat(errors).allSatisfy(error -> assertThat(error).isInstanceOfAny(
                OptimisticLockingFailureException.class, DataIntegrityViolationException.class));
        assertThat(balanceOf(ana)).isEqualByComparingTo("90");
        assertThat(balanceOf(luis)).isEqualByComparingTo("10");
        assertThat(transactionsOf(ana)).isEqualTo(1L);
    }

    /**
     * Runs the task in parallel threads that all start at the same moment,
     * and returns the errors thrown by the attempts that failed.
     */
    private static List<Throwable> runAtTheSameTime(int times, IntConsumer task) {
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Throwable> errors = new CopyOnWriteArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(times)) {
            for (int i = 0; i < times; i++) {
                int attempt = i;
                executor.submit(() -> {
                    try {
                        startSignal.await();
                        task.accept(attempt);
                    } catch (Throwable error) {
                        errors.add(error);
                    }
                });
            }
            startSignal.countDown();
        }
        return errors;
    }
}