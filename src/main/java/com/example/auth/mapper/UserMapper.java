package com.example.auth.mapper;

import com.example.auth.entity.RoleEntity;
import com.example.auth.entity.User;
import com.example.auth.enums.Role;
import com.example.auth.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "role", source = "role", qualifiedByName = "roleEntityToEnum")
    UserResponse toResponse(User user);

    @Named("roleEntityToEnum")
    default Role roleEntityToEnum(RoleEntity role) {
        if (role == null) {
            return Role.USER;
        }
        return Role.valueOf(role.getName());
    }
}
