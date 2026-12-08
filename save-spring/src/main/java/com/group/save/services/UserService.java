package com.group.save.services;

import com.group.save.dto.RegisterRequest;
import com.group.save.dto.UserResponseDto;
import com.group.save.entity.User;
import com.group.save.entity.UserProfile;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface UserService {

    public UserProfile register(RegisterRequest dto);

    public UserResponseDto addRoleToUser(UUID userId, String roleName);

    public UserResponseDto removeRoleToUser(UUID userId, String roleName);

    public List<UserResponseDto> findAllUsers();

    public UserResponseDto findUser(UUID userId);

    public UserResponseDto findUserById(Long userId);

    public UserResponseDto updateEnabled(UUID userId);

    public void deleteUser(UUID publicId);

    public User getCurrentUser();

    public Boolean existenceUsernanme(String username);

    // GET
    List<UserResponseDto> findUsersNotPaidForMonth(YearMonth salaryMonth);

    public UserResponseDto getUserByUsername(String username);

}
