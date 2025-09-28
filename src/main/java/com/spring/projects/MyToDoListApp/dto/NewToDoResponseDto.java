package com.spring.projects.MyToDoListApp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewToDoResponseDto {
    private String Id;
    private String title;
    @JsonProperty("isCompleted")
    private boolean isCompleted;
    private LocalDate createdAt;
    private String createdBy;
    //private boolean deleted;
}
