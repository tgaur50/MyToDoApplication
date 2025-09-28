package com.spring.projects.MyToDoListApp.services;

import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.repositories.UserRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {
    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private UserRepository userRepository;

    @Test
    void testLoadUserByUsername(){
        User user = new User();
        user.setMyId(new ObjectId("e5b3c9f74a1d82f3d0b46e9c"));
        user.setUsername("MyUser");
        user.setPassword("EncodedPassword");
        user.setUserRoles(List.of("USER"));
        when(userRepository.findByUsername("MyUser")).thenReturn(user);
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("MyUser");
        assertThat(userDetails).isNotNull();
        verify(userRepository, times(1)).findByUsername("MyUser");
    }

    @Test
    void testLoadUserByUserNameFailure(){
        when(userRepository.findByUsername(any())).thenReturn(null);
         //UserDetails userDetails =customUserDetailsService.loadUserByUsername("MyUser");
         assertThrows(UsernameNotFoundException.class, ()
                 -> customUserDetailsService.loadUserByUsername("MyUser"));
         verify(userRepository, times(1)).findByUsername(any());
    }
}