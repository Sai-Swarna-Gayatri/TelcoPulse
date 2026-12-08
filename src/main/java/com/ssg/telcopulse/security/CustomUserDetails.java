package com.ssg.telcopulse.security;

import java.util.Collection;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.UserRole;

public class CustomUserDetails implements  UserDetails{

    private final AppUser appUser;

    public CustomUserDetails(AppUser appUser) {
        this.appUser = appUser;
    }

    public AppUser getAppUser()
    {
        return appUser;
    }

    public Long getSubscriberId()
    {
        return appUser.getSubscriber()!=null? appUser.getSubscriber().getId() : null;
    }

    public UserRole getRole()
    {
        return appUser.getRole();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_"+appUser.getRole().name()));
    }

    @Override
    public @Nullable String getPassword() {
       return appUser.getPassword();
    }

    @Override
    public String getUsername() {
        return appUser.getUserName();
    }

}
