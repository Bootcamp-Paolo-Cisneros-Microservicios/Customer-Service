package com.bootcamp.customer_service.service.impl;

import com.bootcamp.customer_service.dto.request.CustomerRequest;
import com.bootcamp.customer_service.dto.response.CustomerResponse;
import com.bootcamp.customer_service.exception.custom.CustomerNotFoundException;
import com.bootcamp.customer_service.mapper.CustomerMapper;
import com.bootcamp.customer_service.model.document.Customer;
import com.bootcamp.customer_service.model.enums.CustomerType;
import com.bootcamp.customer_service.repository.CustomerRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    private static final String CUSTOMER_ID = "customer-1";

    @Mock
    private CustomerRepository customerRepository;

    @Spy
    private CustomerMapper customerMapper = Mappers.getMapper(CustomerMapper.class);

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Captor
    private ArgumentCaptor<Customer> customerCaptor;

    @Test
    void create_whenRequestIsValid_savesMappedCustomerAndReturnsResponse() {
        CustomerRequest request = personalRequest();
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> {
                    Customer toSave = invocation.getArgument(0);
                    toSave.setId(CUSTOMER_ID);
                    return Single.just(toSave);
                });

        customerService.create(request)
                .test()
                .assertNoErrors()
                .assertValue(new CustomerResponse(CUSTOMER_ID, "12345678", "Ana Perez",
                        CustomerType.PERSONAL, "ana@mail.com", "999888777"));

        verify(customerRepository).save(customerCaptor.capture());
        assertThat(customerCaptor.getValue().getDocumentNumber()).isEqualTo("12345678");
        assertThat(customerCaptor.getValue().getCustomerType()).isEqualTo(CustomerType.PERSONAL);
    }

    @Test
    void create_whenRepositoryFails_propagatesError() {
        RuntimeException dbError = new RuntimeException("Database unavailable");
        when(customerRepository.save(any(Customer.class))).thenReturn(Single.error(dbError));

        customerService.create(personalRequest())
                .test()
                .assertError(dbError);
    }

    @Test
    void findAll_whenCustomersExist_returnsAllCustomersMapped() {
        Customer personal = customer(CUSTOMER_ID, CustomerType.PERSONAL);
        Customer business = customer("customer-2", CustomerType.BUSINESS);
        when(customerRepository.findAll()).thenReturn(Flowable.just(personal, business));

        customerService.findAll()
                .test()
                .assertComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0, response -> CUSTOMER_ID.equals(response.id())
                        && response.customerType() == CustomerType.PERSONAL)
                .assertValueAt(1, response -> "customer-2".equals(response.id())
                        && response.customerType() == CustomerType.BUSINESS);
    }

    @Test
    void findAll_whenNoCustomers_completesWithoutValues() {
        when(customerRepository.findAll()).thenReturn(Flowable.empty());

        customerService.findAll()
                .test()
                .assertComplete()
                .assertNoErrors()
                .assertNoValues();
    }

    @Test
    void findById_whenCustomerExists_returnsResponse() {
        when(customerRepository.findById(CUSTOMER_ID))
                .thenReturn(Maybe.just(customer(CUSTOMER_ID, CustomerType.VIP)));

        customerService.findById(CUSTOMER_ID)
                .test()
                .assertNoErrors()
                .assertValue(response -> CUSTOMER_ID.equals(response.id())
                        && response.customerType() == CustomerType.VIP
                        && "Ana Perez".equals(response.name()));
    }

    @Test
    void findById_whenCustomerDoesNotExist_returnsNotFoundError() {
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Maybe.empty());

        customerService.findById(CUSTOMER_ID)
                .test()
                .assertError(CustomerNotFoundException.class)
                .assertError(error -> error.getMessage().equals("Customer not found with id " + CUSTOMER_ID));
    }

    @Test
    void update_whenCustomerExists_updatesFieldsAndKeepsId() {
        Customer existing = customer(CUSTOMER_ID, CustomerType.PERSONAL);
        CustomerRequest request = new CustomerRequest("20123456789", "Ana Perez SAC",
                CustomerType.PYME, "contact@anaperez.com", "014445555");
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Maybe.just(existing));
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

        customerService.update(request, CUSTOMER_ID)
                .test()
                .assertNoErrors()
                .assertValue(new CustomerResponse(CUSTOMER_ID, "20123456789", "Ana Perez SAC",
                        CustomerType.PYME, "contact@anaperez.com", "014445555"));

        verify(customerRepository).save(customerCaptor.capture());
        assertThat(customerCaptor.getValue().getId()).isEqualTo(CUSTOMER_ID);
    }

    @Test
    void update_whenCustomerDoesNotExist_returnsNotFoundErrorAndDoesNotSave() {
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Maybe.empty());

        customerService.update(personalRequest(), CUSTOMER_ID)
                .test()
                .assertError(CustomerNotFoundException.class);

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void delete_whenCustomerExists_deletesCustomer() {
        Customer existing = customer(CUSTOMER_ID, CustomerType.PERSONAL);
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Maybe.just(existing));
        when(customerRepository.delete(existing)).thenReturn(Completable.complete());

        customerService.delete(CUSTOMER_ID)
                .test()
                .assertComplete()
                .assertNoErrors();

        verify(customerRepository).delete(existing);
    }

    @Test
    void delete_whenCustomerDoesNotExist_returnsNotFoundErrorAndDoesNotDelete() {
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Maybe.empty());

        customerService.delete(CUSTOMER_ID)
                .test()
                .assertError(CustomerNotFoundException.class);

        verify(customerRepository, never()).delete(any(Customer.class));
    }

    private static CustomerRequest personalRequest() {
        return new CustomerRequest("12345678", "Ana Perez", CustomerType.PERSONAL,
                "ana@mail.com", "999888777");
    }

    private static Customer customer(String id, CustomerType customerType) {
        return Customer.builder()
                .id(id)
                .documentNumber("12345678")
                .name("Ana Perez")
                .customerType(customerType)
                .email("ana@mail.com")
                .phone("999888777")
                .build();
    }
}
