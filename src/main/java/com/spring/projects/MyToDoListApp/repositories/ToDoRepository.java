package com.spring.projects.MyToDoListApp.repositories;

import com.spring.projects.MyToDoListApp.entities.ToDo;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ToDoRepository extends MongoRepository<ToDo, ObjectId> {
}
