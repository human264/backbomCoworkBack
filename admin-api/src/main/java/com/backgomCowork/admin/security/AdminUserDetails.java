package com.backgomCowork.admin.security;

import com.backgomCowork.core.domain.AdminUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AdminUserDetails implements UserDetails {
    private final AdminUser admin;

    public AdminUserDetails(AdminUser admin) { this.admin = admin; }

    public AdminUser getAdmin() { return admin; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
    @Override public String getPassword() { return admin.getPasswordHash(); }
    @Override public String getUsername() { return admin.getEmail(); }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return admin.isEnabled(); }
}
