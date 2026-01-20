package com.yakovlev.itkspringpractice.controller;

import com.yakovlev.itkspringpractice.dto.ProductDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ObjectMapperTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void objectMapper_ShouldSerializeProductDTOToJson() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Test Product");
        productDTO.setDescription("Test Description");
        productDTO.setPrice(new BigDecimal("99.99"));
        productDTO.setQuantityInStock(10);

        String json = objectMapper.writeValueAsString(productDTO);

        assertNotNull(json);
        assertTrue(json.contains("Test Product"));
        assertTrue(json.contains("99.99"));
        assertTrue(json.contains("10"));
    }

    @Test
    void objectMapper_ShouldDeserializeJsonToProductDTO() throws Exception {
        String json = """
            {
                "name": "Test Product",
                "description": "Test Description",
                "price": 99.99,
                "quantityInStock": 10
            }
            """;

        ProductDTO productDTO = objectMapper.readValue(json, ProductDTO.class);

        assertNotNull(productDTO);
        assertEquals("Test Product", productDTO.getName());
        assertEquals("Test Description", productDTO.getDescription());
        assertEquals(new BigDecimal("99.99"), productDTO.getPrice());
        assertEquals(10, productDTO.getQuantityInStock());
    }

    @Test
    void objectMapper_ShouldHandleNullValues() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Test Product");
        productDTO.setPrice(new BigDecimal("99.99"));
        productDTO.setQuantityInStock(10);

        String json = objectMapper.writeValueAsString(productDTO);
        ProductDTO deserialized = objectMapper.readValue(json, ProductDTO.class);

        assertNotNull(deserialized);
        assertEquals("Test Product", deserialized.getName());
        assertNull(deserialized.getDescription());
        assertEquals(new BigDecimal("99.99"), deserialized.getPrice());
        assertEquals(10, deserialized.getQuantityInStock());
    }
}