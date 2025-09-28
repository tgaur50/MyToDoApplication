package com.spring.projects.MyToDoListApp.services;

import com.spring.projects.MyToDoListApp.dto.ExternalTodos;
import com.spring.projects.MyToDoListApp.dto.ToDoResponseDto;
import com.spring.projects.MyToDoListApp.dto.UserResponseDto;
import com.spring.projects.MyToDoListApp.entities.ToDo;
import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.repositories.ToDoRepository;
import com.spring.projects.MyToDoListApp.repositories.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserToDoService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ToDoRepository toDoRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public User getUserByUserName(String userName) {
        User myUser = null;
        String userId = (String) redisTemplate.opsForValue().get("User:" + userName);
        if (userId != null) {
            ObjectId myUserId = new ObjectId(userId);
            log.info("Fetching the user from redis cache!");
            myUser = (User) redisTemplate.opsForValue().get("User:" + myUserId);
            return myUser;
        }

        log.info("Fetching the user from DB");
        myUser = userRepository.findByUsername(userName);
        if (myUser != null) {
            redisTemplate.opsForValue().set("User:" + myUser.getMyId(), myUser, 30, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set("User:" + myUser.getUsername(), myUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);
        }
        return myUser;
    }

    public boolean isToDoArcheived(ToDo todo){
        boolean isArcheived = false;
        if (todo.isDeleted()){
            isArcheived = true;
        }
        return isArcheived;
    }

    public ToDo findToDoorNull(ObjectId myId){
        ToDo requiredToDo = (ToDo) redisTemplate.opsForValue().get("ToDo:"+myId);
        if (requiredToDo != null){
            log.info("Fetched the todo from Redis!");
            return requiredToDo;
        }
        log.info("Fetching the todo from DB!");
        requiredToDo = toDoRepository.findById(myId).orElseThrow(()
                -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "ToDo not found"));
        redisTemplate.opsForValue().set("ToDo:"+myId, requiredToDo, 30, TimeUnit.MINUTES);
        return requiredToDo;
    }

    public ToDo getToDoById(ObjectId myId){
        ToDo requiredToDo = (ToDo) redisTemplate.opsForValue().get("ToDo:"+myId);
        if (requiredToDo != null){
            log.info("Fetched the todo from Redis!");
            if (!isToDoArcheived(requiredToDo)){
                return requiredToDo;
            }
        }
        log.info("Fetching the todo from DB!");
        requiredToDo = toDoRepository.findById(myId).orElseThrow(()
                -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "ToDo not found"));
        if (!isToDoArcheived(requiredToDo)){
            redisTemplate.opsForValue().set("ToDo:"+myId, requiredToDo, 30, TimeUnit.MINUTES);
            return requiredToDo;
        }else{
            return null;
        }
    }

    public List<UserResponseDto> getAllUsers(List<User> usersList){
        List<UserResponseDto> listUsers = new ArrayList<>();
        for (User user : usersList){
            listUsers.add(new UserResponseDto(user.getMyId().toHexString(),
                    user.getUsername(), user.getEmail(), user.getUserRoles(),
                    getAllTodos(user.getTodoList().stream().filter(t ->
                            !t.isDeleted()).toList())));
        }
        return listUsers;
    }

    public List<ToDoResponseDto> getAllTodos(List<ToDo> todoList){
        List<ToDoResponseDto> listTodos = new ArrayList<>();
        for (ToDo toDo : todoList){
            ToDoResponseDto toDoResponseDto = new ToDoResponseDto();
            toDoResponseDto.setId(toDo.getId().toHexString());
            toDoResponseDto.setTitle(toDo.getTitle());
            toDoResponseDto.setCompleted(toDo.isCompleted());
            toDoResponseDto.setCreatedAt(toDo.getCreatedAt());
            toDoResponseDto.setCreatedBy(toDo.getCreatedBy());
            if (toDo.getUpdatedAt() != null){
                toDoResponseDto.setUpdatedAt(toDo.getUpdatedAt());
                toDoResponseDto.setUpdatedBy(toDo.getUpdatedBy());
            }
            if (toDo.getDeletedAt() != null){
                toDoResponseDto.setDeletedAt(toDo.getDeletedAt());
                toDoResponseDto.setDeletedBy(toDo.getDeletedBy());
                toDoResponseDto.setDeleted(toDo.isDeleted());
            }
            if (toDo.getRestoredAt() != null){
                toDoResponseDto.setRestoredAt(toDo.getRestoredAt());
                toDoResponseDto.setRestoredBy(toDo.getRestoredBy());
                toDoResponseDto.setDeleted(toDo.isDeleted());
            }
            listTodos.add(toDoResponseDto);
        }
        return listTodos;
    }

    public List<UserResponseDto> getAllUsers(){
        List<User> usersList = null;
        usersList = (List<User>) redisTemplate.opsForValue().get("User:all");
        if (usersList!=null){
            log.info("Reading the list of Users from cache!");
            return getAllUsers(usersList);
        }
        log.info("Reading the list of Users from DB!");
        usersList = userRepository.findAll();
        redisTemplate.opsForValue().set("User:all", usersList, 30, TimeUnit.MINUTES);
        return getAllUsers(usersList);
    }

    @Transactional
    public void hardDeleteToDo(List<ToDo> todoList){
        toDoRepository.deleteAll(todoList);
    }

    // ✅ Delete todo
    @Transactional
    public void deleteToDo(ObjectId myId, String userName) throws Exception {
        User authenticatedUser = getUserByUserName(userName);
        boolean isMatch = authenticatedUser.getTodoList().stream().anyMatch(t
                -> t.getId().equals(myId));
        if (authenticatedUser.getUserRoles().contains("ADMIN") && !isMatch){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The ADMIN User cannot delete the TODO item of other user");
        } else if (!isMatch) {
            throw new AccessDeniedException("This todo does not belong to user: "
                    + userName);
        }else {
            ToDo todo = getToDoById(myId);
            todo.setDeleted(true);
            todo.setDeletedAt(LocalDate.now());
            todo.setDeletedBy(authenticatedUser.getUsername());
            ToDo updatedToDo = toDoRepository.save(todo);

            redisTemplate.delete("ToDo:" + todo.getId());
            redisTemplate.delete("User:"+authenticatedUser.getMyId());
            redisTemplate.delete("User:"+authenticatedUser.getUsername());
            redisTemplate.delete("User:all");
        }
    }

    @Transactional
    public List<ToDoResponseDto> createBulkToDos(List<ExternalTodos> bulkExternalToDoList, String userName){
        User user = getUserByUserName(userName);
        List<ToDo> bulkToDoList = bulkExternalToDoList.stream().map(externalTodo -> {
            ToDo toDo = new ToDo();
            toDo.setTitle(externalTodo.getTitle());
            toDo.setCompleted(externalTodo.isCompleted());
            toDo.setCreatedAt(LocalDate.now());
            toDo.setCreatedBy(user.getUsername());
            return toDo;
        }).toList();
        List<ToDo> allToDoList = toDoRepository.saveAll(bulkToDoList);
        if (allToDoList != null){
            user.getTodoList().addAll(allToDoList);
            User updatedUser = userRepository.save(user);
            for (ToDo todo : allToDoList) {
                redisTemplate.opsForValue().set("ToDo:"+todo.getId(), todo, 30, TimeUnit.MINUTES);
            }
            if (updatedUser != null) {
                redisTemplate.opsForValue().set("User:" + updatedUser.getMyId(), updatedUser, 30, TimeUnit.MINUTES);
                redisTemplate.opsForValue().set("User:" + updatedUser.getUsername(), updatedUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);
                redisTemplate.delete("User:all");
            }
        }
        return getAllTodos(allToDoList);
    }
}
