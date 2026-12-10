package com.ecom.webbanhang.dto.chat;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRequest {
    @NotBlank(message = "Tin nhan khong duoc de trong")
    private String message;
}
