package com.taskflow.api.dto.user;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class UpdateUserRequest {
    @NotBlank(message = "Name is required")
    private String name;
    private String profilePictureUrl;
}
