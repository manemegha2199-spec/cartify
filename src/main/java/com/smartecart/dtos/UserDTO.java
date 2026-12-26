package com.smartecart.dtos;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String role;
    private LocalDateTime lastActive;
    private String address;
    private String phone;
}