package com.desofs.project.user.services;

import com.desofs.project.user.dtos.RegisterRequest;
import com.desofs.project.user.dtos.UserDto;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.UUID;

public interface IUserService extends UserDetailsService {
    UserDto register(RegisterRequest request);
    List<UserDto> findAll();
    UserDto findById(UUID id);
    UserDto update(UUID id, UserDto dto, String currentUsername);
}
