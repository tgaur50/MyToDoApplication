package com.spring.projects.MyToDoListApp.dto;

import com.spring.projects.MyToDoListApp.entities.ToDo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {
    private String id;
    private String username;
    private String email;
    private List<String> userRoles;
    private List<ToDoResponseDto> todoList;
}
