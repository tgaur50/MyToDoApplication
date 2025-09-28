package com.spring.projects.MyToDoListApp.services;

import com.spring.projects.MyToDoListApp.dto.*;
import com.spring.projects.MyToDoListApp.entities.ToDo;
import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.repositories.ToDoRepository;
import com.spring.projects.MyToDoListApp.repositories.UserRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.ErrorResponse;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ToDoServiceTest {
    @InjectMocks
    private ToDoService toDoService;
    @Mock
    private ToDoRepository toDoRepository;
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserToDoService userToDoService;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    @SuppressWarnings("rawtypes")
    private ValueOperations valueOperations;

    private static ToDo toDo;
    private static User user;

    @BeforeAll
    static void setup(){
        user = new User();
        user.setMyId(new ObjectId("f5b3c9f74a1d82f3d0b46e9b"));
        user.setUsername("MyUser");
        user.setPassword("EncodedPassword");
        user.setEmail("MyUser@mail.com");
        user.setUserRoles(List.of("ADMIN"));

        toDo = new ToDo();
        toDo.setId(new ObjectId("f5b3c9f74a1d82f3d0b46e9b"));
        toDo.setTitle("Todo 1");
        toDo.setDeleted(false);
        toDo.setCompleted(false);
        user.getTodoList().add(toDo);
    }

    @Test
    void getListToDos() throws Exception {
        List<ToDo> toDoList = new ArrayList<>();
        toDoList.add(toDo);
        List<ToDoResponseDto> toDoResponseDtos = toDoService.getListToDos(toDoList);
        assertNotNull(toDoResponseDtos);
    }

    @Test
    void getListTArcheivedtoDos() throws Exception {
        List<ToDo> toDoList = new ArrayList<>();
        toDoList.add(toDo);
        List<ToDoResponseDto> toDoResponseDtos = toDoService.getListTArcheivedtoDos(toDoList);
        assertNotNull(toDoResponseDtos);
    }

    @Test
    void getAllToDos() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        when(userToDoService.getAllUsers()).thenReturn(new ArrayList<UserResponseDto>());
        List<ToDoResponseDto> listResponseTodos = toDoService.getAllToDos(user.getUsername());
        assertNotNull(listResponseTodos);
    }

    @Test
    void getTheToDO() throws Exception {
        ToDoResponseDto toDoResponseDto = toDoService.getTheToDO(toDo, ToDoResponseDto.class);
        assertNotNull(toDoResponseDto);
    }

    @Test
    void getToDoById() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName(user.getUsername());
        doReturn(toDo).when(userToDoService).getToDoById(toDo.getId());
        ToDoResponseDto toDoResponseDto = toDoService.getToDoById(toDo.getId(),
                user.getUsername());
        assertNotNull(toDoResponseDto);
    }

    @Test
    void createToDo() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName(user.getUsername());
        ToDoCreateDto toDoCreateDto = new ToDoCreateDto();
        toDoCreateDto.setTitle(toDo.getTitle());
        toDoCreateDto.setCompleted(toDo.isCompleted());
        doReturn(toDo).when(toDoRepository).save(any(ToDo.class));
        when(userRepository.save(user)).thenReturn(user);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(), any(TimeUnit.class));
        when(redisTemplate.delete(anyString())).thenReturn(true);
        NewToDoResponseDto newToDoResponseDto = toDoService.createToDo(toDoCreateDto,
                user.getUsername());
        assertNotNull(newToDoResponseDto);
    }

    @Test
    void updateToDoById() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName(user.getUsername());
        doReturn(toDo).when(toDoRepository).save(any(ToDo.class));
        when(userRepository.save(user)).thenReturn(user);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doReturn(toDo).when(userToDoService).getToDoById(toDo.getId());
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(), any(TimeUnit.class));
        when(redisTemplate.delete(anyString())).thenReturn(true);
        UpdatedToDoResponseDto updated = toDoService.updateToDoById(toDo.getId(),
                new ToDoUpdateDto(), user.getUsername());
        assertNotNull(updated);
    }

    @Test
    void toggleToDo() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName(user.getUsername());
        doReturn(toDo).when(userToDoService).getToDoById(toDo.getId());
        doReturn(toDo).when(toDoRepository).save(any(ToDo.class));
        when(userRepository.save(user)).thenReturn(user);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set(anyString(), any(), anyLong(), any(TimeUnit.class));
        when(redisTemplate.delete(anyString())).thenReturn(true);
        ToDoResponseDto responseDto = toDoService.toggleToDo(toDo.getId(), user.getUsername());
        assertNotNull(responseDto);

    }

    @Test
    void getToDosByCompletionStatus() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        doReturn(new ArrayList<UserResponseDto>()).when(userToDoService).getAllUsers();
        List<ToDoResponseDto> listResponseTodos = toDoService.getToDosByCompletionStatus(user.getUsername());
        assertNotNull(listResponseTodos);
    }

    @Test
    void getTodosSortedByDate() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        doReturn(new ArrayList<UserResponseDto>()).when(userToDoService).getAllUsers();
        List<ToDoResponseDto> listResponseTodos = toDoService.getTodosSortedByDate(user.getUsername());
        assertNotNull(listResponseTodos);
    }

    @Test
    void getTodosByTitle() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        doReturn(new ArrayList<UserResponseDto>()).when(userToDoService).getAllUsers();
        List<ToDoResponseDto> listResponseTodos = toDoService.getTodosByTitle("title", user.getUsername());
        assertNotNull(listResponseTodos);
    }

    @Test
    void getToDosBetweenDates() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        doReturn(new ArrayList<UserResponseDto>()).when(userToDoService).getAllUsers();
        List<ToDoResponseDto> listResponseTodos = toDoService.getToDosBetweenDates(null, null,
                user.getUsername());
        assertNotNull(listResponseTodos);
    }

    @Test
    void getAllTodosPerPage() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        doReturn(new ArrayList<UserResponseDto>()).when(userToDoService).getAllUsers();
       // List<ToDoResponseDto> listResponseTodos = toDoService.getAllTodosPerPage(10, user.getUsername());
        assertThrows(RuntimeException.class, () ->  toDoService.getAllTodosPerPage(10, user.getUsername()));
    }

    @Test
    void restoreTodo() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        //doReturn(new ArrayList<UserResponseDto>()).when(userToDoService).getAllUsers();
        doReturn(toDo).when(userToDoService).findToDoorNull(toDo.getId());
        //ToDoResponseDto responseDto = toDoService.restoreTodo(toDo.getId(), user.getUsername());
        assertThrows(ResponseStatusException.class, () ->  toDoService.restoreTodo(toDo.getId(), user.getUsername()));
    }

    @Test
    void getListArcheivedTodos() throws Exception {
        doReturn(user).when(userToDoService).getUserByUserName("MyUser");
        List<ToDoResponseDto> listResponseTodos = toDoService.getListArcheivedTodos(
                user.getUsername());
        assertNotNull(listResponseTodos);
    }
}