package com.book.book.decorator;

import com.book.book.cdi.PricingStrategy;
import jakarta.decorator.Decorator;
import jakarta.decorator.Delegate;
import jakarta.inject.Inject;

@Decorator
public abstract class BookPriceDecorator implements PricingStrategy {
    @Inject @Delegate private PricingStrategy delegate;

    @Override
    public double calculate(double basePrice) {
        System.out.println("[DECORATOR] Applying discount logic");
        return delegate.calculate(basePrice) * 0.9; // 10% discount
    }
}