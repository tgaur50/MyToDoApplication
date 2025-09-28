package com.spring.projects.MyToDoListApp.repositories;

import com.spring.projects.MyToDoListApp.entities.User;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, ObjectId> {
    public User findByUsername(String username);
}
