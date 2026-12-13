package com.stagecraft.interfaces;

/**
 * Interface representing entities or services that require payment or financial compensation,
 * such as cast, crew members, and production expenses.
 */
public interface Payable {
    double getPaymentAmount();
    String getPayeeDetails();
}

