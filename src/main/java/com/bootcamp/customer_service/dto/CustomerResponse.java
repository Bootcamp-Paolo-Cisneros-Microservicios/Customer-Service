package com.bootcamp.customer_service.dto;

import com.bootcamp.customer_service.model.CustomerType;

public record CustomerResponse (
    String id,
    String documentNumber,
    String name,
    CustomerType customerType,
    String email,
    String phone
) {
}
