package com.bootcamp.customer_service.repository;

import com.bootcamp.customer_service.model.document.Customer;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;

public interface CustomerRepository extends RxJava3CrudRepository<Customer, String> {
}
