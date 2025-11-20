package com.backend.service;

import com.backend.dto.UserDto;
import com.backend.exception.ResourceNotFoundException;
import com.backend.model.Role;
import com.backend.model.User;
import com.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDto> listForGuest() {
        return userRepository.findAll().stream()
                .map(u -> UserDto.builder()
                        .id(u.getId())
                        .name(u.getName())
                        .photo(u.getPhoto())
                        .role(u.getRole())
                        .build())
                .collect(Collectors.toList());
    }

    public List<UserDto> listForUserOrAdmin() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public UserDto getById(String id) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toDto(u);
    }

    public UserDto updateUser(String id, UserDto dto, String callerId, Role callerRole) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!callerId.equals(id) && callerRole != Role.ADMIN) {
            throw new IllegalArgumentException("Not authorized");
        }
        u.setName(dto.getName());
        u.setPhoto(dto.getPhoto());
        u.setProfession(dto.getProfession());
        u.setEmail(dto.getEmail());
        u.setPhone(dto.getPhone());
        u.setLocation(dto.getLocation());
        if (dto.getRole() != null && callerRole == Role.ADMIN) {
            u.setRole(dto.getRole());
        }
        userRepository.save(u);
        return toDto(u);
    }

    public void deleteUser(String id, String callerId, Role callerRole) {
        if (!callerId.equals(id) && callerRole != Role.ADMIN) {
            throw new IllegalArgumentException("Not authorized");
        }
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(u);
    }
    public UserDto toDto(User u) {
        return UserDto.builder()
                .id(u.getId())
                .name(u.getName())
                .photo(u.getPhoto())
                .profession(u.getProfession())
                .email(u.getEmail())
                .phone(u.getPhone())
                .location(u.getLocation())
                .role(u.getRole())
                .build();
    }
    public void ensureAdminExists() {
        if (userRepository.findAll().stream().noneMatch(x -> x.getRole() == Role.ADMIN)) {
            User admin = User.builder()
                    .id(UUID.randomUUID().toString())
                    .name("admin")
                    .email("admin@example.com")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }
    }
}
