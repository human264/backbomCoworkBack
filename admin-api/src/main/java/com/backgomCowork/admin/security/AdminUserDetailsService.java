package com.backgomCowork.admin.security;


import com.backgomCowork.admin.repo.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminUserDetailsService implements UserDetailsService {
    private final AdminUserRepository repo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var admin = repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Admin not found"));
        return new AdminUserDetails(admin);
    }
}
