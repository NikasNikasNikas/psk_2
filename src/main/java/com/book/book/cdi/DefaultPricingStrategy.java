package com.book.book.cdi;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DefaultPricingStrategy implements PricingStrategy {
    @Override public double calculate(double basePrice) { return basePrice; }
}