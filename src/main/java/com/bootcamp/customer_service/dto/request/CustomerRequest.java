package com.bootcamp.customer_service.dto.request;

import com.bootcamp.customer_service.model.enums.CustomerType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerRequest(
        @NotBlank String documentNumber,
        @NotBlank String name,
        @NotNull CustomerType customerType,
        @Email String email,
        String phone
) {
}
