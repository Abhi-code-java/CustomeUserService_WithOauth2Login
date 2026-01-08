package com.example.userservice.controller;

import com.example.userservice.dto.UpdateUserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_TEACHER') or #id.toString() == authentication.principal.claims['sub']")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        // UserDetailsService puts the username in 'sub' claim usually.
        // Note: JPA ID is a Long, whereas 'sub' in JWT might be username (String) or
        // ID.
        // In my AuthService, subject is username.
        // So I'll adjust the PreAuthorize or the logic in UserService.
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or #id.toString() == authentication.principal.claims['sub']")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
            @RequestBody UpdateUserRequest updateRequest) {
        return ResponseEntity.ok(userService.updateUser(id, updateRequest));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully!");
    }
}
