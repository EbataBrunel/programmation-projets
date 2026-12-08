package com.group.save.services;

import com.group.save.dto.RegisterRequest;
import com.group.save.dto.UserResponseDto;
import com.group.save.entity.Role;
import com.group.save.entity.User;
import com.group.save.entity.UserProfile;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.UserMapper;
import com.group.save.repository.RoleRepository;
import com.group.save.repository.UserProfileRepository;
import com.group.save.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserProfileRepository userProfileRepository;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, UserProfileRepository userProfileRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.userProfileRepository = userProfileRepository;
    }

    @Override
    public UserProfile register(RegisterRequest dto) {

        if (existenceUsernanme(dto.getUsername())){
            throw new BadRequestException(
                    "Ce nom utilisateur existe déjà."
            );
        }
        Role roleUser = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("ROLE_CUSTOMER");
                    return roleRepository.save(role);
                });

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEnabled(false);
        user.getRoles().add(roleUser);

        userRepository.save(user);

        // création automatique du profil
        UserProfile profile = new UserProfile();
        profile.setUser(user);

        return userProfileRepository.save(profile);
    }

    @Override
    public UserResponseDto addRoleToUser(UUID userId, String roleName) {
        User user = findUByPublicId(userId);

        Role role = findRoleByName(roleName);

        user.getRoles().add(role);

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponseDto removeRoleToUser(UUID userId, String roleName) {

        User user = findUByPublicId(userId);

        Role role = findRoleByName(roleName);

        user.getRoles().remove(role);

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public List<UserResponseDto> findAllUsers() {
        return userRepository.findAll()
                .stream()
                .sorted(
                        Comparator
                                .comparing(
                                        (User user) -> user.getProfile() != null
                                                ? user.getProfile().getLastName()
                                                : null,
                                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                                )
                                .thenComparing(
                                        user -> user.getProfile() != null
                                                ? user.getProfile().getFirstName()
                                                : null,
                                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                                )
                )
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    public UserResponseDto findUser(UUID userId) {
        User user = findUByPublicId(userId);
        return userMapper.toDto(user);
    }

    @Override
    public UserResponseDto findUserById(Long userId) {
        User user = findUById(userId);
        return userMapper.toDto(user);
    }

    @Override
    public UserResponseDto updateEnabled(UUID userId) {
        User user = findUByPublicId(userId);
        if (user.isEnabled()){
            user.setEnabled(false);
        }else{
          user.setEnabled(true);
        }

        User userSave = userRepository.save(user);
        return userMapper.toDto(userSave);
    }

    @Override
    @Transactional
    public void deleteUser(UUID publicId) {
        User user = findUByPublicId(publicId);
        user.getRoles().clear(); // obligatoire
        userRepository.save(user);
        userRepository.delete(user);
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getPrincipal().equals("anonymousUser")) {

            throw new RuntimeException("Utilisateur non authentifié");
        }

        String username;

        // Cas standard Spring Security
        if (authentication.getPrincipal() instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        }
        // Cas JWT custom
        else if (authentication.getPrincipal() instanceof String) {
            username = (String) authentication.getPrincipal();
        }
        else {
            throw new RuntimeException("Impossible de récupérer l'utilisateur");
        }

        User user = findUserByName(username);
        return user;
    }

    @Override
    public Boolean existenceUsernanme(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public List<UserResponseDto> findUsersNotPaidForMonth(YearMonth salaryMonth) {
        return userRepository
                .findUsersNotPaidForMonth(salaryMonth)
                .stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    public UserResponseDto getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        return userMapper.toDto(user);
    }

    private User findUById(Long userId) {
        if (userId == null) {
            throw new BadRequestException(
                    "L'identifiant d'utilisateur est obligatoire."
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable."
                        )
                );
    }

    private User findUByPublicId(UUID userId) {
        if (userId == null) {
            throw new BadRequestException(
                    "L'identifiant d'utilisateur est obligatoire."
            );
        }

        return userRepository.findByPublicId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable."
                        )
                );
    }

    private User findUserByName(String username) {
        if (username == null) {
            throw new BadRequestException(
                    "Le nom utilisateur est obligatoire."
            );
        }

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

    }

    private Role findRoleByName(String roleName) {
        if (roleName == null) {
            throw new BadRequestException(
                    "Le nom du rôle est obligatoire."
            );
        }

        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rôle introuvable"));

    }

}
