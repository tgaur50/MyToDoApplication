package com.spring.projects.MyToDoListApp.services;

import com.spring.projects.MyToDoListApp.dto.*;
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
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ToDoService {
    @Autowired
    private ToDoRepository toDoRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserToDoService userToDoService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public List<ToDoResponseDto> getListToDos(List<ToDo> listTodos) throws Exception {
        List<ToDoResponseDto> todoList = new ArrayList<>();
        for (ToDo todo: listTodos) {
            if (!todo.isDeleted()) {
                todoList.add(getTheToDO(todo, ToDoResponseDto.class));
            }
        }
        return todoList;
    }

    public List<ToDoResponseDto> getListTArcheivedtoDos(List<ToDo> listTodos) throws Exception {
        List<ToDoResponseDto> todoList = new ArrayList<>();
        for (ToDo todo: listTodos) {
            if (todo.isDeleted()) {
                todoList.add(getTheToDO(todo, ToDoResponseDto.class));
            }
        }
        return todoList;
    }

    // ✅ Get all todos for a user (cache list)
    public List<ToDoResponseDto> getAllToDos(String userName) throws Exception {
        User user = userToDoService.getUserByUserName(userName);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User "
                    + userName + " not found!");
        }
        if (user.getUserRoles().contains("ADMIN")){
            List<UserResponseDto> userList = userToDoService.getAllUsers();
            if (userList != null){
                return userList.stream().flatMap(u
                        -> u.getTodoList().stream()).toList();
            }
        }
        return getListToDos(user.getTodoList());
    }

    @SuppressWarnings("unchecked")
    public <T> T getTheToDO(ToDo toDo, Class<T> responseType) throws Exception{
        if (responseType.equals(NewToDoResponseDto.class)){
            return (T) new NewToDoResponseDto(toDo.getId().toHexString(), toDo.getTitle(),
                    toDo.isCompleted(), toDo.getCreatedAt(), toDo.getCreatedBy());
        } else if (responseType.equals(UpdatedToDoResponseDto.class)) {
            return (T) new UpdatedToDoResponseDto(toDo.getId().toHexString(), toDo.getTitle(),
                    toDo.isCompleted(), toDo.getCreatedAt(), toDo.getCreatedBy(),
                    toDo.getUpdatedAt(), toDo.getUpdatedBy());
        } else if (responseType.equals(ToDoResponseDto.class)) {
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
            return (T) toDoResponseDto;
        }
        throw new IllegalArgumentException("Unsupported response type: " + responseType);
    }

    // ✅ Get single todo (check cache first)
    public ToDoResponseDto getToDoById(ObjectId myId, String userName) throws Exception {
        User user = userToDoService.getUserByUserName(userName);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User " + userName + " not found!");
        }

        boolean isMatch = user.getTodoList().stream()
                .anyMatch(todo -> todo.getId().equals(myId));
        if (user.getUserRoles().contains("ADMIN") && !isMatch){
            return getTheToDO(userToDoService.getToDoById(myId), ToDoResponseDto.class);
        }
        else if (!isMatch) {
            throw new AccessDeniedException("This todo does not belong to user: " + userName);
        }else{
            return getTheToDO(userToDoService.getToDoById(myId), ToDoResponseDto.class);
        }
    }

    // ✅ Create todo
    @Transactional
    public NewToDoResponseDto createToDo(ToDoCreateDto todo, String userName) throws Exception {
        User user = userToDoService.getUserByUserName(userName);
        ToDo newTodo = new ToDo();
        newTodo.setTitle(todo.getTitle());
        newTodo.setCompleted(todo.isCompleted());
        newTodo.setCreatedAt(LocalDate.now());
        newTodo.setCreatedBy(user.getUsername());
        ToDo saved = toDoRepository.save(newTodo);
        user.getTodoList().add(saved);
        User updatedUser = userRepository.save(user);
        redisTemplate.opsForValue().set("ToDo:" + saved.getId(), saved, 30, TimeUnit.MINUTES);
        if (updatedUser != null) {
            redisTemplate.opsForValue().set("User:" + updatedUser.getMyId(), updatedUser, 30, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set("User:" + updatedUser.getUsername(), updatedUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);
            redisTemplate.delete("User:all");
        }
        return getTheToDO(saved, NewToDoResponseDto.class);
    }

    // ✅ Update todo
    @Transactional
    public UpdatedToDoResponseDto updateToDoById(ObjectId myId, ToDoUpdateDto newToDo, String userName) throws Exception {
        User authenticatedUser = userToDoService.getUserByUserName(userName);
        boolean isUpdated = false;
        boolean isMatch = authenticatedUser.getTodoList().stream().anyMatch(t
                -> t.getId().equals(myId));
        if (authenticatedUser.getUserRoles().contains("ADMIN") && !isMatch){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The ADMIN User cannot update the TODO item of other user");
        } else if (!isMatch) {
            throw new AccessDeniedException("This todo does not belong to user: " + userName);
        }else {
            ToDo existing = userToDoService.getToDoById(myId);
            if (newToDo.getTitle() != null && !Objects.equals(existing.getTitle(), newToDo.getTitle())) {
                existing.setTitle(newToDo.getTitle());
                isUpdated = true;
            } else if (!Objects.equals(existing.isCompleted(), newToDo.isCompleted())) {
                existing.setCompleted(newToDo.isCompleted());
                isUpdated = true;
            }

            if (isUpdated){
                existing.setUpdatedAt(LocalDate.now());
                existing.setUpdatedBy(authenticatedUser.getUsername());
            }
            ToDo updated = toDoRepository.save(existing);
            redisTemplate.opsForValue().set("ToDo:" + updated.getId(), updated, 30, TimeUnit.MINUTES);
            if (authenticatedUser != null) {
                authenticatedUser.getTodoList().removeIf(t -> t.getId().equals(updated.getId()));
                authenticatedUser.getTodoList().add(updated);
                User updatedUser = userRepository.save(authenticatedUser);
                if (updatedUser != null) {
                    redisTemplate.opsForValue().set("User:" + updatedUser.getMyId(), updatedUser, 30, TimeUnit.MINUTES);
                    redisTemplate.opsForValue().set("User:" + updatedUser.getUsername(), updatedUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);
                    redisTemplate.delete("User:all");
                }
            }
            return getTheToDO(updated, UpdatedToDoResponseDto.class);
        }
    }

    public ToDoResponseDto toggleToDo(ObjectId myId, String userName) throws Exception {
        User authenticatedUser = userToDoService.getUserByUserName(userName);
        boolean isMatch = authenticatedUser.getTodoList().stream().anyMatch(t
                -> t.getId().equals(myId));
        if (authenticatedUser.getUserRoles().contains("ADMIN") && !isMatch){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The ADMIN User cannot toggle the TODO item of other user");
        } else if (!isMatch) {
            throw new AccessDeniedException("This todo does not belong to user: "
                    + userName);
        }else {
            ToDo existing = userToDoService.getToDoById(myId);
            if (existing == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ToDo not found!");
            }
            existing.setCompleted(!existing.isCompleted());
            existing.setUpdatedAt(LocalDate.now());
            existing.setUpdatedBy(authenticatedUser.getUsername());
            ToDo updated = toDoRepository.save(existing);
            if (updated == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ToDo not updated!");
            }
            redisTemplate.opsForValue().set("ToDo:" + updated.getId(), updated, 30, TimeUnit.MINUTES);
            //User user = getUserByUserName(userName);
            if (authenticatedUser != null) {
                authenticatedUser.getTodoList().removeIf(t -> t.getId().equals(updated.getId()));
                authenticatedUser.getTodoList().add(updated);
                User updatedUser = userRepository.save(authenticatedUser);
                if (updatedUser != null) {
                    redisTemplate.opsForValue().set("User:" + updatedUser.getMyId(), updatedUser, 30, TimeUnit.MINUTES);
                    redisTemplate.opsForValue().set("User:" + updatedUser.getUsername(), updatedUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);
                    redisTemplate.delete("User:all");
                }
            }
            return getTheToDO(updated, ToDoResponseDto.class);
        }
    }

    public List<ToDoResponseDto> getToDosByCompletionStatus(String userName) throws Exception {
        List<ToDoResponseDto> toDoList = getAllToDos(userName);
        if (toDoList!=null){
            toDoList = toDoList.stream().filter(ToDoResponseDto::isCompleted).toList();
        }
        return toDoList;
    }

    public List<ToDoResponseDto> getTodosSortedByDate(String userName) throws Exception {
        List<ToDoResponseDto> sortedDateToDoList = getAllToDos(userName);
        if (sortedDateToDoList!=null){
            sortedDateToDoList = sortedDateToDoList.stream()
                    .sorted(Comparator.comparing(ToDoResponseDto::getCreatedAt).reversed()).toList();
        }
        return sortedDateToDoList;
    }

    public List<ToDoResponseDto> getTodosByTitle(String title, String userName) throws Exception {
        List<ToDoResponseDto> todoListByTitle = getAllToDos(userName);
        if (todoListByTitle != null){
            todoListByTitle = todoListByTitle.stream().filter(t
                    -> t.getTitle().toLowerCase().contains(title)).toList();
        }
        return todoListByTitle;
    }

    public List<ToDoResponseDto> getToDosBetweenDates(LocalDate startDate,
                                           LocalDate endDate,
                                           String userName) throws Exception {
        List<ToDoResponseDto> todoListBetweenDates = getAllToDos(userName);
        if (todoListBetweenDates != null){
            todoListBetweenDates = todoListBetweenDates.stream().filter(t
                    -> (t.getCreatedAt().isAfter(startDate)
                    && t.getCreatedAt().isBefore(endDate))).toList();
        }
        return todoListBetweenDates;
    }

    public List<ToDoResponseDto> getAllTodosPerPage(int page, String userName) throws Exception {
        List<ToDoResponseDto> allToDos = getAllToDos(userName);
        log.info("All todos size: " + allToDos.size());
        if (allToDos!=null && !allToDos.isEmpty()){
            for (int k = 0; k < 5; k++){
                log.info("Index: " + k + "/nTitle: " + allToDos.get(k).getTitle());
            }
            if (page >= 1 && page <= (allToDos.size()/10+1)){
                int startIndex = (page-1)*10;
                int endIndex = Math.min(page*10, allToDos.size());
                for (int i = startIndex; i < endIndex; i++){
                    ToDoResponseDto t = allToDos.get(i);
                    log.info("Index: " + i + "\nID: "+t.getId() + "\ntitle: "
                            + t.getTitle());
                }
                return allToDos.subList(startIndex, endIndex);
            }else{
                throw new IndexOutOfBoundsException("Given page number is out of the bounds " +
                        "of the total Todos");
            }
        }else{
            throw new RuntimeException("There is no ToDo items present in the " +
                    "list currently!");
        }
    }

    @Transactional
    public ToDoResponseDto restoreTodo(ObjectId myId, String userName) throws Exception {
        User authenticatedUser = userToDoService.getUserByUserName(userName);
        if (authenticatedUser.getUserRoles().contains("ADMIN")){
            ToDo toDo = userToDoService.findToDoorNull(myId);
            if (toDo != null && toDo.isDeleted()){
                toDo.setDeleted(false);
                toDo.setRestoredAt(LocalDate.now());
                toDo.setRestoredBy(authenticatedUser.getUsername());
                ToDo saved = toDoRepository.save(toDo);
                redisTemplate.opsForValue().set("ToDo:"+saved.getId(), saved, 30, TimeUnit.MINUTES);
                redisTemplate.delete("User:all");
                return getTheToDO(saved, ToDoResponseDto.class);
            }
            else{
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The ToDo item is " +
                        "either already available or not found.");
            }
        }else{
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The User: "
                    + authenticatedUser.getUsername() + " is not an ADMIN user.");
        }
    }

    public List<ToDoResponseDto> getListArcheivedTodos(String userName) throws Exception {
        User authenticatedUser = userToDoService.getUserByUserName(userName);
        if (authenticatedUser == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User " + userName + " not found!");
        }
        if (authenticatedUser.getUserRoles().contains("ADMIN")){
            List<UserResponseDto> userList = userToDoService.getAllUsers();
            if (userList != null){
                //return getListTArcheivedtoDos(userList.stream().flatMap(u
                //        -> u.getTodoList().stream().filter(ToDo::isDeleted)).toList());
                return userList.stream().flatMap(u -> u.getTodoList().stream().filter(ToDoResponseDto::isDeleted)).toList();
            }
        }
        return authenticatedUser.getTodoList().stream().filter(ToDo::isDeleted).map(k -> {
            try {
                return getTheToDO(k, ToDoResponseDto.class);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).toList();
    }
}