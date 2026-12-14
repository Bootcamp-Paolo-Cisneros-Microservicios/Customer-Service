package com.bootcamp.customer_service.service;

import com.bootcamp.customer_service.dto.CustomerRequest;
import com.bootcamp.customer_service.dto.CustomerResponse;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

public interface CustomerService {
    Single<CustomerResponse> create(CustomerRequest request);
    Flowable<CustomerResponse> findAll();
    Single<CustomerResponse> findById(String id);
    Single<CustomerResponse> update(CustomerRequest request, String id);
    Completable delete(String id);
}
