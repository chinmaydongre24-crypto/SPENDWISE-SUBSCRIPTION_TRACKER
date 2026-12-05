package com.spendwise.auth.security;

import com.spendwise.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpendWiseUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public SpendWiseUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findCredentialsByEmail(username)
                .map(credentials -> new SpendWiseUserDetails(
                        credentials.getId(),
                        credentials.getEmail(),
                        credentials.getPasswordHash(),
                        credentials.getStatus()))
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password."));
    }
}
