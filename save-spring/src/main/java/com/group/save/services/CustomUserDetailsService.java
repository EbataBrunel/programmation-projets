package com.group.save.services;

import com.group.save.entity.User;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));;
        if (user == null){
            throw new UsernameNotFoundException("Utilisateur introuvable avec username: " + username);
        }
        return new CustomUserDetails(user);
    }
}
