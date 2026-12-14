package com.bootcamp.customer_service.model.document;

import com.bootcamp.customer_service.model.enums.CustomerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "customers")
public class Customer {

    @Id
    private String id;
    private String documentNumber;
    private String name;
    private CustomerType customerType;
    private String email;
    private String phone;

}
