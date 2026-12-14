package com.bootcamp.customer_service.dto.response;

import com.bootcamp.customer_service.model.enums.CustomerType;

public record CustomerResponse (
    String id,
    String documentNumber,
    String name,
    CustomerType customerType,
    String email,
    String phone
) {
}
