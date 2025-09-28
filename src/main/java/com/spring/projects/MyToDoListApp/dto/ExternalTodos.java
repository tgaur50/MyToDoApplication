package com.spring.projects.MyToDoListApp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExternalTodos {
    private String userId;
    private String id;
    private String title;
    private boolean completed;
}
