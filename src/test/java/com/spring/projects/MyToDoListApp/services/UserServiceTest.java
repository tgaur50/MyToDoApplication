package com.spring.projects.MyToDoListApp.services;

import com.spring.projects.MyToDoListApp.dto.UserCreateDto;
import com.spring.projects.MyToDoListApp.dto.UserResponseDto;
import com.spring.projects.MyToDoListApp.dto.UserUpdateDto;
import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.repositories.UserRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @InjectMocks
    private UserService userService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    @Mock
    @SuppressWarnings("rawtypes")
    private ValueOperations valueOperations;
    @Mock
    private UserToDoService userToDoService;

    private static User user;

    @BeforeAll
    static void setup(){
        user = new User();
        user.setMyId(new ObjectId("f5b3c9f74a1d82f3d0b46e9b"));
        user.setUsername("MyUser");
        user.setPassword("EncodedPassword");
        user.setEmail("MyUser@mail.com");
        user.setUserRoles(List.of("ADMIN"));
    }

    @Test
    public void testCreateUser(){
        UserCreateDto userCreateDto = new UserCreateDto();
        userCreateDto.setUsername("User1");
        userCreateDto.setPassword("Password1");
        userCreateDto.setEmail("user@mail.com");
        when(passwordEncoder.encode(userCreateDto.getPassword())).thenReturn("EncodedPassword");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // For ValueOperations.set(...) which is void, do nothing (default) — but show explicit no-op:
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(),
                any(TimeUnit.class));

        String encoded = passwordEncoder.encode(userCreateDto.getPassword());

        User savedUser = new User();
        savedUser.setMyId(new ObjectId("e5b3c9f74a1d82f3d0b46e9c"));
        savedUser.setUsername(userCreateDto.getUsername());
        savedUser.setPassword(encoded);
        savedUser.setEmail(userCreateDto.getEmail());
        savedUser.setUserRoles(userCreateDto.getUserRoles());

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        //ACT
        UserResponseDto userResponseDto = userService.createUser(userCreateDto);

        //Assert
        assertEquals(userCreateDto.getUsername(), userResponseDto.getUsername());
        assertThat(userResponseDto).isNotNull();
        assertThat(userResponseDto.getId()).isEqualTo("e5b3c9f74a1d82f3d0b46e9c");
        assertThat(userResponseDto.getUsername()).isEqualTo("User1");

        // verify interactions
        verify(passwordEncoder, atLeastOnce()).encode("Password1");
        verify(userRepository, atLeastOnce()).save(any(User.class));
        // verify redis set called at least once (cache and username key)
        verify(valueOperations, atLeastOnce()).set(startsWith("User:"), any(), anyLong(), any(TimeUnit.class));
        // if you delete a key
        verify(redisTemplate, atLeastOnce()).delete(startsWith("User:"));

    }

    @Test
    void getUser() {
        //when(userService.getUser(user)).thenReturn(new UserResponseDto());
        UserResponseDto userResponseDto = userService.getUser(user);
        assertThat(userResponseDto).isNotNull();
    }

    @Test
    void getUserById() {
        // arrange
        // make sure getUserByUserName stub is safe for spies
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");

        // If userService checks cache via redisTemplate.opsForValue().get("User:..."), stub that:
        //when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        // simulate cache miss (so service falls back to repository)
        //when(valueOperations.get(startsWith("User:"))).thenReturn(null);

        // normal repo behavior
        //when(userRepository.findById(user.getMyId())).thenReturn(Optional.of(user));

        // act
        UserResponseDto userResponseDto = userService.getUserById(user.getMyId(), user.getUsername());

        // assert - check DTO fields (stronger than just not null)
        assertNotNull(userResponseDto);
        assertEquals(user.getMyId().toHexString(), userResponseDto.getId());
        assertEquals(user.getUsername(), userResponseDto.getUsername());
        assertEquals(user.getEmail(), userResponseDto.getEmail());
        assertEquals(user.getUserRoles(), userResponseDto.getUserRoles()); // change accessor names to match your DTO

        // verify interactions - ensure the SUT actually used the mocks
        verify(userToDoService, times(1)).getUserByUserName("MyUser");
        // Verify repository not called
        verify(userRepository, never()).findById(any());
        verify(redisTemplate, never()).opsForValue();
        verify(valueOperations, never()).set(startsWith("User:"), any(), anyLong(), any(TimeUnit.class));
    }


    @Test
    void testGetUserById() {
        when(userRepository.findById(user.getMyId())).thenReturn(Optional.ofNullable(user));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(),
                any(TimeUnit.class));
        User user1 = userService.getUserById(user.getMyId());
        assertThat(user1).isNotNull();
        verify(userRepository, times(1)).findById(any());
    }

    @Test
    void updateUser() {
        UserUpdateDto userUpdateDto = new UserUpdateDto();
        userUpdateDto.setEmail("user1@mail.com");
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        UserResponseDto userResponseDto = userService.updateUser(user.getMyId(),
                userUpdateDto, user.getUsername());
        assertThat(userResponseDto).isNotNull();
        verify(userToDoService, atLeastOnce()).getUserByUserName(anyString());
    }

    @Test
    void deleteUserById() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        doNothing().when(userRepository).deleteById(user.getMyId());
        userService.deleteUserById(user.getMyId(), user.getUsername());
        verify(userRepository, atLeastOnce()).deleteById(any());
    }

    @Test
    void getEncodedPassword() {
        when(passwordEncoder.encode(user.getPassword())).thenReturn("EncodedMyPassword");
        String encoded = userService.getEncodedPassword(user.getPassword());
        assertEquals(encoded, "EncodedMyPassword");
        verify(passwordEncoder, times(1)).encode(anyString());
    }
}