package com.spring.projects.MyToDoListApp;

import com.spring.projects.MyToDoListApp.controllers.UserController;
import com.spring.projects.MyToDoListApp.dto.*;
import com.spring.projects.MyToDoListApp.entities.ToDo;
import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.services.UserService;
import com.spring.projects.MyToDoListApp.services.UserToDoService;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

import java.time.LocalDate;
import java.util.*;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class UserControllerUnitTest {

	@Mock
	private UserToDoService userToDoService;

	@InjectMocks
	private UserController userController;

	private List<UserResponseDto> userList;
	private ListUsersDto expectedWrapper;

	@BeforeEach
	void setUp() {
		// build sample users (same as your current code)
		User user1 = new User();
		user1.setMyId(new ObjectId("e5b3c9f74a1d82f3d0b46e9c"));
		user1.setUsername("dummy_user1");
		user1.setPassword("dummy_password1");
		user1.setEmail("dummy_email1");

		User user2 = new User();
		user2.setMyId(new ObjectId("7af28d1c53e9b0f64d3c1a8e"));
		user2.setUsername("dummy_user2");
		user2.setPassword("dummy_password2");
		user2.setEmail("dummy_email2");

		// build todo lists and UserResponseDto like you already have
		List<ToDoResponseDto> user1List = new ArrayList<>();
		ToDoResponseDto t1 = new ToDoResponseDto();
		t1.setId("6dsfdfsd45dfd");
		t1.setTitle("dummy_todo1");
		t1.setCompleted(true);
		t1.setCreatedAt(LocalDate.now());
		t1.setCreatedBy(user1.getUsername());
		user1List.add(t1);

		ToDoResponseDto t2 = new ToDoResponseDto();
		t2.setId("5dsfdfsd45dfd");
		t2.setTitle("dummy_todo2");
		t2.setCompleted(false);
		t2.setCreatedAt(LocalDate.now());
		t2.setCreatedBy(user1.getUsername());
		user1List.add(t2);

		List<ToDoResponseDto> user2List = new ArrayList<>();
		ToDoResponseDto t3 = new ToDoResponseDto();
		t3.setId("8dsfdfsd45dfd");
		t3.setTitle("dummy_todo3");
		t3.setCompleted(true);
		t3.setCreatedAt(LocalDate.now());
		t3.setCreatedBy(user2.getUsername());
		user2List.add(t3);

		ToDoResponseDto t4 = new ToDoResponseDto();
		t4.setId("9dsfdfsd45dfd");
		t4.setTitle("dummy_todo4");
		t4.setCompleted(false);
		t4.setCreatedAt(LocalDate.now());
		t4.setCreatedBy(user2.getUsername());
		user2List.add(t4);

		userList = new ArrayList<>();
		userList.add(new UserResponseDto(user1.getMyId().toHexString(), user1.getUsername(), user1.getEmail(), user1.getUserRoles(), user1List));
		userList.add(new UserResponseDto(user2.getMyId().toHexString(), user2.getUsername(), user2.getEmail(), user2.getUserRoles(), user2List));

		expectedWrapper = new ListUsersDto();
		expectedWrapper.setListUsers(userList);
	}

	@Test
	void testGetAllUsers_returnsWrapperWithList() {
		// Arrange: stub service to return the wrapper or list depending on service signature
		when(userToDoService.getAllUsers()).thenReturn(userList); // use wrapper if service returns wrapper

		// Act
		ResponseEntity<?> response = userController.getAllUsers();

		// Assert
		assertThat(response.getStatusCodeValue()).isEqualTo(200);
		assertThat(response.getBody()).isInstanceOf(ListUsersDto.class);

		ListUsersDto wrapper = (ListUsersDto) response.getBody();
		assertThat(wrapper.getListUsers()).isEqualTo(userList);

		verify(userToDoService, times(1)).getAllUsers();

	}
}

