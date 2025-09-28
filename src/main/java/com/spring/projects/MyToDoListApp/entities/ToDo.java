package com.spring.projects.MyToDoListApp.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class ToDo {
    @Id
    private ObjectId id;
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
    private boolean deleted = false;
}
