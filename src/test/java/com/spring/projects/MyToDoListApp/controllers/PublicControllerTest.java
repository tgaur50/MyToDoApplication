package com.spring.projects.MyToDoListApp.controllers;

import com.spring.projects.MyToDoListApp.dto.UserCreateDto;
import com.spring.projects.MyToDoListApp.dto.UserResponseDto;
import com.spring.projects.MyToDoListApp.services.UserService;
import com.spring.projects.MyToDoListApp.services.UserToDoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PublicControllerTest {
    private UserService userService;
    //@InjectMocks
    //private UserRepository userRepository;
    @InjectMocks
    private UserToDoService userToDoService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserResponseDto userResponseDto;


    @Test
    public void testCreateUsers(){
        userService = new UserService();
        //when(userService.createUser(any(UserCreateDto.class))).thenReturn(new UserResponseDto());
        UserCreateDto userCreateDto = new UserCreateDto();
        userCreateDto.setUsername("User1");
        userCreateDto.setPassword("Password");
        userCreateDto.setEmail("user@mail.com");
        when(passwordEncoder.encode(userCreateDto.getPassword()))
                .thenReturn("EncodedPassword");
        UserResponseDto userResponseDto = userService.createUser(userCreateDto);
        verify(userService, times(1)).createUser(userCreateDto);
    }
}