package com.backend.controller;

import com.backend.dto.UserDto;
import com.backend.model.Role;
import com.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/public/users")
    public ResponseEntity<List<UserDto>> publicList() {
        return ResponseEntity.ok(userService.listForGuest());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> privateList() {
        return ResponseEntity.ok(userService.listForUserOrAdmin());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable String id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> update(@PathVariable String id, @RequestBody UserDto dto, Authentication auth) {
        String callerId = auth.getName();
        Role callerRole = extractRole(auth);
        return ResponseEntity.ok(userService.updateUser(id, dto, callerId, callerRole));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> delete(@PathVariable String id, Authentication auth) {
        String callerId = auth.getName();
        Role callerRole = extractRole(auth);
        userService.deleteUser(id, callerId, callerRole);
        return ResponseEntity.noContent().build();
    }

    private Role extractRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .findFirst()
                .map(g -> Role.valueOf(g.getAuthority().replace("ROLE_", "")))
                .orElse(Role.GUEST);
    }
}
