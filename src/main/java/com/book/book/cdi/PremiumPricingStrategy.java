package com.book.book.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

@Alternative
@ApplicationScoped
public class PremiumPricingStrategy implements PricingStrategy {
    @Override public double calculate(double basePrice) { return basePrice * 1.2; }
}