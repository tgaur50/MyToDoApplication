package com.spring.projects.MyToDoListApp.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.spring.projects.MyToDoListApp.dto.ApiError;
import com.spring.projects.MyToDoListApp.dto.UserDto;
import com.spring.projects.MyToDoListApp.util.JwtUtil;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.intercept.RunAsImplAuthenticationProvider;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ProviderManager;

class AuthControllerDiffblueTest {
    /**
     * Method under test: {@link AuthController#login(UserDto)}
     */
    @Test
    void testLogin() {
        //   Diffblue Cover was unable to write a Spring test,
        //   so wrote a non-Spring test instead.
        //   Diffblue AI was unable to find a test

        ArrayList<AuthenticationProvider> providers = new ArrayList<>();
        providers.add(new RunAsImplAuthenticationProvider());
        ProviderManager authenticationManager = new ProviderManager(providers);
        JwtUtil jwtUtil = new JwtUtil();
        AuthController authController = new AuthController(authenticationManager, jwtUtil, new RedisTemplate<>());
        UserDto user = mock(UserDto.class);
        when(user.getUsername()).thenThrow(new BadCredentialsException("Msg"));
        ResponseEntity<?> actualLoginResult = authController.login(user);
        verify(user).getUsername();
        assertEquals("Login Failed", ((ApiError) actualLoginResult.getBody()).getCode());
        assertEquals("Login is failed due to invalid credentials!", ((ApiError) actualLoginResult.getBody()).getMessage());
        assertEquals(400, ((ApiError) actualLoginResult.getBody()).getStatus());
        assertEquals(400, actualLoginResult.getStatusCodeValue());
        assertTrue(actualLoginResult.hasBody());
        assertTrue(actualLoginResult.getHeaders().isEmpty());
    }
}
