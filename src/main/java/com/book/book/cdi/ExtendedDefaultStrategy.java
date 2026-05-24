package com.book.book.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Specializes;

@Specializes
@ApplicationScoped
public class ExtendedDefaultStrategy extends DefaultPricingStrategy {
    @Override public double calculate(double basePrice) { return super.calculate(basePrice) * 1.1; }
}