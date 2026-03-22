package com.example.auth.service.impl;

import com.example.auth.dto.CreateUserRequest;
import com.example.auth.dto.PageResponse;
import com.example.auth.dto.UpdateUserRequest;
import com.example.auth.dto.UserResponse;
import com.example.auth.common.search.KeywordSearch;
import com.example.auth.common.search.KeywordSearchSupport;
import com.example.auth.entity.RoleEntity;
import com.example.auth.entity.User;
import com.example.auth.exception.BusinessException;
import com.example.auth.mapper.UserMapper;
import com.example.auth.repository.RoleRepository;
import com.example.auth.repository.UserRepository;
import com.example.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final KeywordSearchSupport keywordSearchSupport;

    @Override
    @Transactional(readOnly = true)
    @KeywordSearch(
            entity = User.class,
            fields = {"firstName", "lastName", "username", "email"}
    )
    public PageResponse<UserResponse> findAll(Pageable pageable, String search) {
        Page<User> page = keywordSearchSupport.findAllOrSearch(
                userRepository,
                () -> userRepository.findAll(pageable),
                pageable,
                search,
                User.class
        );
        return PageResponse.<UserResponse>builder()
                .content(page.getContent().stream().map(userMapper::toResponse).toList())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .page(page.getNumber())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        User user = userRepository.findByIdWithRoleAndPermissions(id)
                .orElseThrow(() -> new BusinessException(404, "User not found"));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.findByEmail(email).isPresent()) {
            throw new BusinessException(409, "Email already exists");
        }
        String username = normalizeUsername(request.getUsername());
        if (userRepository.findByUsername(username).isPresent()) {
            throw new BusinessException(409, "Username already exists");
        }
        RoleEntity roleEntity = roleRepository.findByName(request.getRole().name())
                .orElseThrow(() -> new BusinessException(400, "Unknown role"));
        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(roleEntity)
                .build();
        userRepository.save(user);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "User not found"));
        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            user.setFirstName(request.getFirstName().trim());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setLastName(request.getLastName().trim());
        }
        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            String username = normalizeUsername(request.getUsername());
            if (!username.equals(user.getUsername()) && userRepository.findByUsername(username).isPresent()) {
                throw new BusinessException(409, "Username already exists");
            }
            user.setUsername(username);
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String email = normalizeEmail(request.getEmail());
            if (!email.equals(user.getEmail()) && userRepository.findByEmail(email).isPresent()) {
                throw new BusinessException(409, "Email already exists");
            }
            user.setEmail(email);
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setRefreshToken(null);
            user.setRefreshTokenExpiresAt(null);
        }
        if (request.getRole() != null) {
            RoleEntity roleEntity = roleRepository.findByName(request.getRole().name())
                    .orElseThrow(() -> new BusinessException(400, "Unknown role"));
            user.setRole(roleEntity);
        }
        userRepository.save(user);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new BusinessException(404, "User not found");
        }
        userRepository.deleteById(id);
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private static String normalizeUsername(String username) {
        return username.trim().toLowerCase();
    }
}
