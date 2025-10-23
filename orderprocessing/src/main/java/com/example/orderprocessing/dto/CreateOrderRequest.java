package com.example.orderprocessing.dto;


import com.example.orderprocessing.model.OrderItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    @NotBlank(message = "customerId must not be blank")
    private String customerId;


    @NotEmpty(message = "items must not be empty")
    private List<OrderItem> items;
}
