package com.onlinestore.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDtoRequest(@NotBlank(message = "The field have not to be blank")
                              String email,
                              @NotBlank(message = "The field have not to be blank")
                              String password) {
}
