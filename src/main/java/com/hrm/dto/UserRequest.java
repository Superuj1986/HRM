package com.hrm.dto;

import com.hrm.model.User.UserStatus;
import lombok.*;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {
    private String username;
    private String password;
    private String email;
    private String phone;
    private UserStatus status;
    private Set<String> roleIds;
}