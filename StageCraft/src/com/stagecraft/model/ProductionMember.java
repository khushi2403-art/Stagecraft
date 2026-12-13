package com.stagecraft.model;

import com.stagecraft.interfaces.Payable;
import java.io.Serializable;

/**
 * Abstract base class representing any individual working on a film production.
 * Demonstrates abstraction, encapsulation, and interface implementation.
 */
public abstract class ProductionMember implements Serializable, Payable {
    private static final long serialVersionUID = 1L;

    private String memberId;
    private String name;
    private String contactInfo;
    private double baseCompensation;

    public ProductionMember(String memberId, String name, String contactInfo, double baseCompensation) {
        this.memberId = memberId;
        this.name = name;
        this.contactInfo = contactInfo;
        setBaseCompensation(baseCompensation);
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public double getBaseCompensation() {
        return baseCompensation;
    }

    public void setBaseCompensation(double baseCompensation) {
        if (baseCompensation < 0) {
            this.baseCompensation = 0.0;
        } else {
            this.baseCompensation = baseCompensation;
        }
    }

    /**
     * Abstract method defining the core responsibilities of this member.
     * Demonstrates abstraction and required polymorphism in derived classes.
     */
    public abstract String getResponsibilities();

    @Override
    public double getPaymentAmount() {
        return this.baseCompensation;
    }

    @Override
    public String getPayeeDetails() {
        return this.name + " (" + this.memberId + ") - " + this.contactInfo;
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Name: %-20s | Contact: %-22s | Compensation: Rs. %,12.2f",
                memberId, name, contactInfo, baseCompensation);
    }
}

