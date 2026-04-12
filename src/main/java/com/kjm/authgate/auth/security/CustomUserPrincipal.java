package com.kjm.authgate.auth.security;

import com.kjm.authgate.auth.entity.CloudUser;
import com.kjm.authgate.user.domain.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserPrincipal implements UserDetails {

//    private final User user;
    private final CloudUser user;

    public CustomUserPrincipal(CloudUser user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 권한이 하나만 있는 경우
        String role = user.getRole();
        if (role == null || role.isEmpty()) {
            return List.of();
        }

        Role roleEnum;

        try {
            roleEnum = Role.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return List.of();
        }

        return List.of(new SimpleGrantedAuthority(roleEnum.getKey()));

    }

    @Override
    public String getPassword() {
        return user.getUserPw();
    }

    @Override
    public String getUsername() {
        return user.getUserId();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
