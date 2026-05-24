package com.book.book.cdi;

public interface PricingStrategy {
    double calculate(double basePrice);
}