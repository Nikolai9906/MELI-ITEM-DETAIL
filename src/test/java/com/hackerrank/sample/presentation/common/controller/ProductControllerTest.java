package com.hackerrank.sample.presentation.common.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.sample.application.Application;
import com.hackerrank.sample.application.common.IProductService;
import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.domain.common.Product;
import com.hackerrank.sample.presentation.common.dto.ProductRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createNewProduct_shouldReturnCreatedProduct() throws Exception {
        // given
        ProductRequestDTO request = ProductRequestDTO.builder()
                .name("Laptop")
                .category("ELECTRONICS")
                .price(new BigDecimal("2000.00"))
                .build();

        Product created = Product.builder()
                .id("1")
                .name("Laptop")
                .category(Category.ELECTRONICS)
                .price(new BigDecimal("2000.00"))
                .build();

        // MUY IMPORTANTE: stub del mock
        Mockito.doReturn(created)
                .when(productService)
                .createProduct(any(Product.class));

        // when / then
        mockMvc.perform(
                        post("/products")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.category").value("ELECTRONICS"))
                .andExpect(jsonPath("$.price").value(2000.00));

        Mockito.verify(productService).createProduct(any(Product.class));
    }

    @Test
    void getProductById_shouldReturnProduct() throws Exception {
        Product product = Product.builder()
                .id("123e4567-e89b-12d3-a456-426614174000")
                .name("Book")
                .category(Category.BOOKS)
                .price(new BigDecimal("10.00"))
                .build();

        when(productService.getProductById(product.getId())).thenReturn(product);

        mockMvc.perform(get("/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value("Book"));
    }

    @Test
    void getAllProducts_shouldReturnList() throws Exception {
        Product p1 = Product.builder()
                .id("1")
                .name("TV")
                .category(Category.ELECTRONICS)
                .price(new BigDecimal("1000.00"))
                .build();
        Product p2 = Product.builder()
                .id("2")
                .name("Book")
                .category(Category.BOOKS)
                .price(new BigDecimal("20.00"))
                .build();

        when(productService.getAllProducts(null, null, null, 0, 10))
                .thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/products")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("TV"))
                .andExpect(jsonPath("$[1].name").value("Book"));
    }

    @Test
    void deleteProductById_shouldReturnDeletedProduct() throws Exception {
        String id = "123e4567-e89b-12d3-a456-426614174000";

        Product deleted = Product.builder()
                .id(id)
                .name("Old TV")
                .category(Category.ELECTRONICS)
                .price(new BigDecimal("500.00"))
                .build();

        when(productService.deleteProductById(id)).thenReturn(deleted);

        mockMvc.perform(delete("/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Old TV"));
    }

    @Test
    void getProductById_withInvalidUUID_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/products/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest());
    }
}