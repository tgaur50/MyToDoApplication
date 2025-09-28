package com.spring.projects.MyToDoListApp.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class User {
    @Id
    private ObjectId myId;
    @NonNull
    private String username;
    @NonNull
    private String password;
    @NonNull
    private String email;
    private LocalDate creationDate;
    private List<String> userRoles;
    @DBRef
    //@JsonManagedReference
    private List<ToDo> todoList = new ArrayList<>();

}
