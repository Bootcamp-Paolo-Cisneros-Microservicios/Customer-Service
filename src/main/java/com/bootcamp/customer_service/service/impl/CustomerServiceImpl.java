package com.bootcamp.customer_service.service.impl;

import com.bootcamp.customer_service.dto.request.CustomerRequest;
import com.bootcamp.customer_service.dto.response.CustomerResponse;
import com.bootcamp.customer_service.exception.custom.CustomerNotFoundException;
import com.bootcamp.customer_service.mapper.CustomerMapper;
import com.bootcamp.customer_service.model.document.Customer;
import com.bootcamp.customer_service.repository.CustomerRepository;
import com.bootcamp.customer_service.service.interfaces.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    public Single<CustomerResponse> create(CustomerRequest customerRequest) {
        log.info("Creating customer with document {}", customerRequest.documentNumber());
        Customer customer = customerMapper.toCustomer(customerRequest);
        return customerRepository.save(customer).map(customerMapper::toCustomerResponse);
    }

    @Override
    public Flowable<CustomerResponse> findAll() {
        log.debug("Finding all customers");
        return customerRepository.findAll()
                .map(customerMapper::toCustomerResponse);
    }

    @Override
    public Single<CustomerResponse> findById(String id) {
        log.debug("Finding customer {}", id);
        return findCustomer(id)
                .map(customerMapper::toCustomerResponse);
    }

    @Override
    public Single<CustomerResponse> update(CustomerRequest customerRequest, String id) {
        log.info("Updating customer {}", id);
        return findCustomer(id)
                .flatMap(customer -> {
                    customerMapper.updateCustomer(customer, customerRequest);
                    return customerRepository.save(customer);
                })
                .map(customerMapper::toCustomerResponse);
    }

    @Override
    public Completable delete(String id) {
        log.info("Deleting customer {}", id);
        return findCustomer(id)
                .flatMapCompletable(customerRepository::delete);
    }

    private Single<Customer> findCustomer(String id) {
        return customerRepository.findById(id)
                .switchIfEmpty(Single.error(new CustomerNotFoundException(id)));
    }



}
