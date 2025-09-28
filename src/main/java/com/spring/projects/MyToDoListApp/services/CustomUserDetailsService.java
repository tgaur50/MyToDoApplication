package com.spring.projects.MyToDoListApp.services;

import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user!=null){
            return org.springframework.security.core.userdetails.
                    User.builder().username(user.getUsername())
                    .password(user.getPassword()).roles(user.getUserRoles()
                            .toArray(new String[0])).build();
        }
        throw new UsernameNotFoundException("User not found with username " + username);
    }
}
