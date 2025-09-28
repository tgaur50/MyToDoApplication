package com.spring.projects.MyToDoListApp.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.concurrent.TimeUnit;

import com.spring.projects.MyToDoListApp.dto.UserDto;
import com.spring.projects.MyToDoListApp.util.JwtUtil;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private JwtUtil jwtUtil;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private RedisTemplate<String, Object> redisTemplate;
    @SuppressWarnings("rawtypes")
    @Mock private ValueOperations valueOperations;

    // DON'T use @InjectMocks here — create controller explicitly to avoid injection ambiguity
    // Use the controller constructor. Change constructor args to match your actual AuthController.
    private AuthController authController;

    @Test
    void login() {
        // Arrange
        // Build authController explicitly with mocks (prefer constructor injection in controller)
        authController = new AuthController(authenticationManager, jwtUtil, redisTemplate);

        UserDto userDto = new UserDto();
        userDto.setUsername("ABC");
        userDto.setPassword("ABC123");

        // authenticationManager stub
        Authentication auth = new UsernamePasswordAuthenticationToken(userDto.getUsername(), null);
        doReturn(auth).when(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));

        // jwtUtil stubs
        doReturn("dummyAccess").when(jwtUtil).generateAccessToken(anyString());
        doReturn("dummyRefresh").when(jwtUtil).generateRefreshToken(anyString());

        // Redis stubbing: make opsForValue() return mocked ValueOperations and stub delete/set
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(), any(TimeUnit.class));
        // If your code expects delete() to return boolean:
        when(redisTemplate.delete(anyString())).thenReturn(true);

        // Act
        ResponseEntity<?> response = authController.login(userDto);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(redisTemplate).opsForValue();
        verify(valueOperations).set(startsWith("Refresh:"), any(), anyLong(), any(TimeUnit.class));
    }
}
