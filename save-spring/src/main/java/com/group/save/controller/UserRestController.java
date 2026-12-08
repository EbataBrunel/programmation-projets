package com.group.save.controller;

import com.group.save.dto.RoleResponseDto;
import com.group.save.dto.UserResponseDto;
import com.group.save.services.RoleService;
import com.group.save.services.UserService;
import jakarta.websocket.server.PathParam;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserRestController {

    private final UserService userService;
    private final RoleService roleService;

    public UserRestController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/roles")
    public ResponseEntity<List<RoleResponseDto>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @PreAuthorize("hasRole('SUPADMIN')")
    @PostMapping("/{userId}/roles/{roleName}")
    public ResponseEntity<UserResponseDto> addRoleUser(
            @PathVariable UUID userId,
            @PathVariable String roleName
    ){
        return ResponseEntity.ok(userService.addRoleToUser(userId, roleName));
    }

    @PreAuthorize("hasRole('SUPADMIN')")
    @DeleteMapping("/{userId}/roles/{roleName}")
    public ResponseEntity<UserResponseDto> removeRoleUser(
            @PathVariable UUID userId,
            @PathVariable String roleName
    ) {
        return ResponseEntity.ok(
                userService.removeRoleToUser(userId, roleName)
        );
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAll(){
        return ResponseEntity.ok(userService.findAllUsers());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable UUID userId){
        return ResponseEntity.ok(userService.findUser(userId));
    }

    @GetMapping("/id/{userId}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long userId){
        return ResponseEntity.ok(userService.findUserById(userId));
    }

    //@PreAuthorize("hasRole('SUPADMIN')")
    @PutMapping("/update-enabled/{publicId}")
    public ResponseEntity<UserResponseDto> updateUserEnabled(@PathVariable UUID publicId){
        return ResponseEntity.ok(userService.updateEnabled(publicId));
    }

    @PreAuthorize("hasRole('SUPADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID publicId){
        userService.deleteUser(publicId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get/{username}")
    public ResponseEntity<UserResponseDto> findUserByUsername(
            @PathVariable String username
    ){
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }

    @GetMapping("/not-paid")
    public ResponseEntity<List<UserResponseDto>> findUsersNotPaidForMonth(
            @RequestParam int year,
            @RequestParam int month
    ) {

        YearMonth salaryMonth = YearMonth.of(year, month);

        return ResponseEntity.ok(
                userService.findUsersNotPaidForMonth(salaryMonth)
        );
    }

    @GetMapping("/not-paid/current")
    public ResponseEntity<List<UserResponseDto>> findUsersNotPaidForCurrentMonth() {

        YearMonth currentMonth = YearMonth.now();

        return ResponseEntity.ok(
                userService.findUsersNotPaidForMonth(currentMonth)
        );
    }
}
