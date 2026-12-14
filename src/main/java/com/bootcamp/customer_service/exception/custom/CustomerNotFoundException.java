package com.bootcamp.customer_service.exception.custom;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(String id) {
        super("Customer not found with id " + id);
    }
}
