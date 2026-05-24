package com.book.book.service;

import com.book.book.cdi.PremiumPricingStrategy;
import com.book.book.entity.Book;
import com.book.book.cdi.PricingStrategy;
import com.book.book.interceptor.Loggable;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import jakarta.persistence.*;
import java.util.List;

/**
 * Demonstrates OptimisticLockException handling
 */
@Stateless
public class BookService {

    @PersistenceContext(unitName = "libraryPU")
    private EntityManager em;

    @Inject
    private PricingStrategy pricingStrategy;

    @Loggable  // ← Demonstrates interceptor
    public List<Book> findAll() {
        return em.createQuery("SELECT b FROM Book b", Book.class).getResultList();
    }

    @Loggable
    public void create(Book book) {
        // Apply pricing strategy before saving
        if (book.getPrice() != null) {
            double calculatedPrice = pricingStrategy.calculate(book.getPrice());
            book.setPrice(calculatedPrice);
            System.out.println("[PRICING] Original: " + book.getPrice() /
                    (pricingStrategy instanceof PremiumPricingStrategy ? 1.2 : 1) +
                    " → Final: " + calculatedPrice + " using " + pricingStrategy.getClass().getSimpleName());
        }
        em.persist(book);
    }

    /**
     * 1.1 What happens to current transaction when OptimisticLockException occurs?
     *     The transaction is automatically marked for rollback and becomes unusable.
     *     Any further operations will fail.
     *
     * 1.2 What happens to EntityManager? How to save after exception?
     *     The EntityManager becomes invalid/closed because its transaction is rolled back.
     *     To save after exception: You MUST start a NEW transaction with a NEW EntityManager.
     *     Using @TransactionAttribute(REQUIRES_NEW) creates a fresh transaction context.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)  // ← KEY FIX
    public Book updateWithRetry(Long id, String newTitle, double newPrice, int maxRetries) {
        int attempts = 0;
        while (attempts < maxRetries) {
            try {
                // Each retry gets fresh entity from DB
                Book book = em.find(Book.class, id);
                if (book == null) throw new IllegalArgumentException("Book not found with id: " + id);

                book.setTitle(newTitle);
                book.setPrice(pricingStrategy.calculate(newPrice));
                em.flush(); // Forces version check

                System.out.println("✓ Update successful on attempt " + (attempts + 1));
                return book;

            } catch (OptimisticLockException e) {
                System.out.println("⚠ OptimisticLockException caught on attempt " + (attempts + 1) +
                        " - " + e.getMessage());
                attempts++;

                if (attempts >= maxRetries) {
                    throw new OptimisticLockException("Failed after " + maxRetries + " retries", e);
                }

                // EntityManager is cleared automatically in REQUIRES_NEW transaction
                // Just retry - new transaction gives fresh EM
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
            }
        }
        throw new OptimisticLockException("Unexpected error");
    }

    /**
     * Demonstrates the conflict manually for testing
     */
    public Book triggerConflictDemo(Long id) {
        // Load entity first time
        Book original = em.find(Book.class, id);
        System.out.println("Original version: " + original.getVersion());

        // Simulate concurrent modification from another transaction
        EntityManager em2 = em.getEntityManagerFactory().createEntityManager();
        try {
            em2.getTransaction().begin();
            Book conflicting = em2.find(Book.class, id);
            conflicting.setTitle("CONFLICTING UPDATE");
            conflicting.setPrice(999.99);
            em2.getTransaction().commit();
            System.out.println("Conflicting update committed, new version: " + conflicting.getVersion());
        } finally {
            em2.close();
        }

        // Now try to update original - will throw OptimisticLockException
        original.setTitle("My Update");
        original.setPrice(49.99);

        // This will trigger the retry mechanism
        return updateWithRetry(id, "Resolved Title", 49.99, 3);
    }

    public Book applyPricingStrategy(Long id) {
        Book book = em.find(Book.class, id);
        if (book != null && book.getPrice() != null) {
            double newPrice = pricingStrategy.calculate(book.getPrice());
            book.setPrice(newPrice);
            em.merge(book);
            System.out.println("Applied pricing strategy: " + pricingStrategy.getClass().getSimpleName() +
                    " → New price: " + newPrice);
        }
        return book;
    }
}