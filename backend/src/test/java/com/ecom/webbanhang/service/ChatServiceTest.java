package com.ecom.webbanhang.service;

import com.ecom.webbanhang.entity.Category;
import com.ecom.webbanhang.entity.Product;
import com.ecom.webbanhang.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {
    @Mock
    private ProductRepository productRepository;

    @Test
    void answersOrderHelpWithoutSearchingProducts() {
        var response = new ChatService(productRepository).reply("Cách thanh toán và đặt hàng?");

        assertEquals("ORDER_HELP", response.getIntent());
        assertFalse(response.getReply().isBlank());
        assertEquals(List.of(), response.getProducts());
    }

    @Test
    void suggestsMatchingInStockProducts() {
        Category category = Category.builder().name("Serum").build();
        Product product = Product.builder()
                .id(12L)
                .name("Serum dưỡng da")
                .description("Dành cho da khô")
                .price(new BigDecimal("299000"))
                .quantity(8)
                .category(category)
                .build();

        when(productRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(product)));

        var response = new ChatService(productRepository).reply("Tìm serum cho da khô");

        assertEquals("PRODUCT_SEARCH", response.getIntent());
        assertEquals(1, response.getProducts().size());
        assertEquals("Serum dưỡng da", response.getProducts().get(0).getName());
    }
}
