package com.orderservice.module.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orderservice.event.EventPublisher;
import com.orderservice.module.order.controller.createOrder.CreateOrderItemRequest;
import com.orderservice.module.order.controller.createOrder.CreateOrderRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EventPublisher eventPublisher;

    @Test
    void createGetUpdateDelete_flow_withItems() throws Exception {
        doNothing().when(eventPublisher).publishOrderEvent(org.mockito.ArgumentMatchers.any());

        CreateOrderItemRequest i1 = new CreateOrderItemRequest();
        i1.setProductName("Book");
        i1.setQuantity(2);
        CreateOrderItemRequest i2 = new CreateOrderItemRequest();
        i2.setProductName("Pen");
        i2.setQuantity(3);
        CreateOrderRequest req = new CreateOrderRequest();
        req.setCustomerName("Alice");
        req.setItems(List.of(i1, i2));

        // Create
        MvcResult createResult = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/orders/")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.customerName", is("Alice")))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andReturn();

        String body = createResult.getResponse().getContentAsString();
        Long id = objectMapper.readTree(body).get("id").asLong();

        // Get by id
        mockMvc.perform(get("/api/orders/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.intValue())))
                .andExpect(jsonPath("$.items", hasSize(2)));

        // List all
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));

        // Update (legacy single product)
        CreateOrderRequest upd = new CreateOrderRequest();
        upd.setCustomerName("Alice2");
        upd.setProductName("Notebook");
        upd.setQuantity(1);

        mockMvc.perform(put("/api/orders/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(upd)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName", is("Alice2")))
                .andExpect(jsonPath("$.productName", is("Notebook")))
                .andExpect(jsonPath("$.items", anyOf(nullValue(), hasSize(0))));

        mockMvc.perform(delete("/api/orders/{id}", id))
                .andExpect(status().isNoContent());


        mockMvc.perform(get("/api/orders/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/orders/{id}", 99999))
                .andExpect(status().isNotFound());
    }
}
