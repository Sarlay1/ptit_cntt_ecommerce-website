package com.ecom.webbanhang.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatProductSuggestion {
    private Long id;
    private String name;
    private String categoryName;
    private String imageUrl;
    private BigDecimal price;
    private Integer quantity;
}
