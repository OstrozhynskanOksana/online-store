package com.onlinestore.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterDtoRequest(@NotBlank(message = "The field have not to be blank")
                                 @Email(message = "Email is incorrect")
                                 String email,

                                 @NotBlank(message = "The field have not to be blank")
                                 @Size(min = 8, max = 100,
                                       message = "The password have to be between 8 and 100 size")
                                 String password) {
}
