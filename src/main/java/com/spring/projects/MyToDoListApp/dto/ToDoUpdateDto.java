package com.spring.projects.MyToDoListApp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ToDoUpdateDto {
    @NonNull
    private String title;
    @JsonProperty("isCompleted")
    private boolean isCompleted;
    //private boolean deleted = false;
}
