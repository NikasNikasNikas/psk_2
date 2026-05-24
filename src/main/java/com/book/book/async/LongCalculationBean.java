package com.book.book.async;

import jakarta.ejb.AsyncResult;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.Stateless;
import java.util.concurrent.Future;

/**
 * 2.1 Can async component join caller's transaction?
 *     NO - @Asynchronous methods run in a SEPARATE transaction context.
 *     The caller's transaction is NOT propagated.
 *
 * 2.2 Can use @RequestScoped EntityManager?
 *     NO - Async methods run on different thread, request scope is inactive.
 *     Would cause ContextNotActiveException.
 *     Use @Dependent or @ApplicationScoped instead.
 */
@Stateless  // Changed from @ApplicationScoped for proper EJB async
public class LongCalculationBean {

    @Asynchronous
    public Future<String> runLongTask() throws InterruptedException {
        System.out.println("[ASYNC] Starting long calculation on thread: " + Thread.currentThread().getName());
        Thread.sleep(2000); // Simulates heavy work
        System.out.println("[ASYNC] Calculation finished");
        return new AsyncResult<>("Task completed after 2 seconds");
    }

    @Asynchronous
    public Future<Integer> calculatePriceWithDiscount(double originalPrice) throws InterruptedException {
        Thread.sleep(1000);
        int discountedPrice = (int)(originalPrice * 0.85);
        return new AsyncResult<>(discountedPrice);
    }
}