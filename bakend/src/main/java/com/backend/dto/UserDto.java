package com.backend.dto;
import com.backend.model.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
    private String id;
    private String name;
    private String photo;
    private String profession;
    private String email;
    private String phone;
    private String location;
    private Role role;
}
