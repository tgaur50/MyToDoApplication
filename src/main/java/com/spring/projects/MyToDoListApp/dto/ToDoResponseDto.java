package com.spring.projects.MyToDoListApp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ToDoResponseDto {
    private String Id;
    @NonNull
    private String title;
    @JsonProperty("isCompleted")
    private boolean isCompleted;
    private LocalDate createdAt;
    private String createdBy;
    private LocalDate updatedAt;
    private String updatedBy;
    private LocalDate deletedAt;
    private String deletedBy;
    private LocalDate restoredAt;
    private String restoredBy;
    private boolean deleted;
}
