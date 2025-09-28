package com.spring.projects.MyToDoListApp.services;

import com.spring.projects.MyToDoListApp.dto.ExternalTodos;
import com.spring.projects.MyToDoListApp.dto.ToDoResponseDto;
import com.spring.projects.MyToDoListApp.dto.UserResponseDto;
import com.spring.projects.MyToDoListApp.entities.ToDo;
import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.repositories.ToDoRepository;
import com.spring.projects.MyToDoListApp.repositories.UserRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserToDoServiceTest {
    @InjectMocks
    private UserToDoService userToDoService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ToDoRepository toDoRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    @SuppressWarnings("rawtypes")
    private ValueOperations valueOperations;

    @Test
    void getUserByUserName() {
        User user = new User();
        user.setMyId(new ObjectId("e5b3c9f74a1d82f3d0b46e9c"));
        user.setUsername("MyUser");
        user.setPassword("EncodedPassword");
        user.setEmail("MyUser@mail.com");
        user.setUserRoles(List.of("USER"));
        when(userRepository.findByUsername(any())).thenReturn(user);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(),
                any(TimeUnit.class));
        User resUser = userToDoService.getUserByUserName("MyUser");
        assertEquals(resUser.getEmail(), user.getEmail());
    }

    @Test
    void isToDoArcheived() {
        ToDo todo = new ToDo();
        todo.setDeleted(true);
        //when(userToDoService.isToDoArcheived(todo)).thenReturn(true);
        boolean isArcheived = userToDoService.isToDoArcheived(todo);
        assertEquals(isArcheived, true);
    }

    @Test
    void isToDoArcheivedFailure() {
        ToDo todo = new ToDo();
        todo.setDeleted(false);
        //when(userToDoService.isToDoArcheived(todo)).thenReturn(true);
        boolean isArcheived = userToDoService.isToDoArcheived(todo);
        assertEquals(isArcheived, false);
    }

    @Test
    void findToDoorNull() {
        ObjectId todoId = new ObjectId("e5b3c9f74a1d82f3d0b46e9c");
        ToDo toDo = new ToDo();
        toDo.setId(todoId);
        toDo.setTitle("Todo 1");
        toDo.setCompleted(false);
        toDo.setDeleted(false);
        when(toDoRepository.findById(todoId)).thenReturn(Optional.of(toDo));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(),
                any(TimeUnit.class));
        ToDo resTodo = userToDoService.findToDoorNull(todoId);
        assertEquals(resTodo.getTitle(), toDo.getTitle());
    }

    @Test
    void findToDoorNullFailure() {
        ObjectId todoId = new ObjectId("e5b3c9f74a1d82f3d0b46e9c");
        when(toDoRepository.findById(any())).thenReturn(Optional.empty());
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        lenient().doNothing().when(valueOperations).set(anyString(), any(), anyLong(),
                any(TimeUnit.class));
        assertThrows(ResponseStatusException.class, () -> userToDoService.findToDoorNull(todoId));
    }

    @Test
    void getToDoById() {
        ToDo toDo = new ToDo();
        toDo.setId(new ObjectId("e5b3c9f74a1d82f3d0b46e9c"));
        toDo.setTitle("MyUser 1");
        toDo.setCompleted(false);
        toDo.setDeleted(false);
        when(toDoRepository.findById(toDo.getId())).thenReturn(Optional.of(toDo));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(),
                any(TimeUnit.class));
        ToDo toDo1 = userToDoService.getToDoById(toDo.getId());
        assertEquals(toDo1.getTitle(), toDo.getTitle());
    }

    @Test
    void getAllUsers() {
        List<User> usersList = new ArrayList<>();
        List<UserResponseDto> resList = userToDoService.getAllUsers(usersList);
        assertThat(resList).isNotNull();
    }

    @Test
    void getAllTodos() {
        List<ToDo> todoList = new ArrayList<>();
        List<ToDoResponseDto> resTodoList = userToDoService.getAllTodos(todoList);
        assertThat(resTodoList).isNotNull();
    }

    @Test
    void testGetAllUsers() {
        when(userRepository.findAll()).thenReturn(new ArrayList<User>());
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(), any(TimeUnit.class));
        List<UserResponseDto> usersList = userToDoService.getAllUsers();
        assertThat(usersList).isNotNull();
    }

    @Test
    void hardDeleteToDo() {
        List<ToDo> toDoList = new ArrayList<>();
        doNothing().when(toDoRepository).deleteAll(toDoList);
        userToDoService.hardDeleteToDo(toDoList);
        verify(toDoRepository, times(1)).deleteAll(any());
    }

    @Test
    void deleteToDo() throws Exception {
        // Arrange
        ObjectId todoId = new ObjectId("e5b3c9f74a1d82f3d0b46e9c");
        ToDo toDo = new ToDo();
        toDo.setId(todoId);
        toDo.setTitle("Todo 1");
        toDo.setCompleted(false);
        toDo.setDeleted(false);

        User user = new User();
        user.setMyId(new ObjectId("f5b3c9f74a1d82f3d0b46e9b"));
        user.setUsername("MyUser");
        user.setPassword("EncodedPassword");
        user.setEmail("MyUser@mail.com");
        user.setUserRoles(List.of("USER"));
        user.setTodoList(new ArrayList<>());
        user.getTodoList().add(toDo);

        when(userRepository.findByUsername("MyUser")).thenReturn(user);
        when(toDoRepository.findById(todoId)).thenReturn(Optional.of(toDo));

        // simulate save returns the same ToDo (or a new object if you prefer)
        when(toDoRepository.save(any(ToDo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Redis stubbing
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.delete(anyString())).thenReturn(true);

        // Act
        userToDoService.deleteToDo(todoId, user.getUsername());

        // Assert: capture saved ToDo and assert it was updated
        ArgumentCaptor<ToDo> todoCaptor = ArgumentCaptor.forClass(ToDo.class);
        verify(toDoRepository, times(1)).save(todoCaptor.capture());
        ToDo saved = todoCaptor.getValue();

        assertThat(saved).isNotNull();
        assertThat(saved.isDeleted()).isTrue();
        assertThat(saved.getDeletedAt()).isNotNull();
        assertThat(saved.getDeletedBy()).isEqualTo("MyUser");

        // Verify Redis delete calls (keys must match how your service constructs them)
        verify(redisTemplate).delete("ToDo:" + todoId);
        verify(redisTemplate).delete("User:" + user.getMyId());
        verify(redisTemplate).delete("User:" + user.getUsername());
        verify(redisTemplate).delete("User:all");
    }


    @Test
    void createBulkToDos() {
        User user = new User();
        user.setMyId(new ObjectId("f5b3c9f74a1d82f3d0b46e9b"));
        user.setUsername("MyUser");
        user.setPassword("EncodedPassword");
        user.setEmail("MyUser@mail.com");
        user.setUserRoles(List.of("USER"));

        List<ExternalTodos> bulkList = new ArrayList<>();
        List<ToDo> todoBulkList = new ArrayList<>();
        when(userRepository.findByUsername("MyUser")).thenReturn(user);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(), any(TimeUnit.class));
        when(toDoRepository.saveAll(todoBulkList)).thenReturn(new ArrayList<ToDo>());
        when(userRepository.save(user)).thenReturn(user);
        //when(userToDoService.createBulkToDos(bulkList, user.getUsername())).thenReturn(new ArrayList<ToDoResponseDto>());
        List<ToDoResponseDto> toDoResponseDtos = userToDoService.createBulkToDos(bulkList, user.getUsername());
        assertThat(toDoResponseDtos).isNotNull();
    }
}