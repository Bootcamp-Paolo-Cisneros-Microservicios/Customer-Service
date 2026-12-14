package com.bootcamp.customer_service.mapper;

import com.bootcamp.customer_service.dto.request.CustomerRequest;
import com.bootcamp.customer_service.dto.response.CustomerResponse;
import com.bootcamp.customer_service.model.document.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "id", ignore = true)
    Customer toCustomer(CustomerRequest customerRequest);

    CustomerResponse toCustomerResponse(Customer customer);

    @Mapping(target = "id", ignore = true)
    void updateCustomer(@MappingTarget Customer customer, CustomerRequest customerRequest);

}
