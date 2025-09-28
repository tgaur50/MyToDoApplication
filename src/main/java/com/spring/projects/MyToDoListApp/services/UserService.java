package com.spring.projects.MyToDoListApp.services;

import com.spring.projects.MyToDoListApp.dto.UserCreateDto;
import com.spring.projects.MyToDoListApp.dto.UserResponseDto;
import com.spring.projects.MyToDoListApp.dto.UserUpdateDto;
import com.spring.projects.MyToDoListApp.entities.ToDo;
import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.repositories.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserToDoService userToDoService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final static String USER_REDIS_KEY = "User:";

    public UserResponseDto getUser(User user){
        UserResponseDto userResponseDto = new UserResponseDto(user.getMyId().toHexString(),
                user.getUsername(), user.getEmail(), user.getUserRoles(),
                userToDoService.getAllTodos(user.getTodoList().stream().filter(t
                        -> !t.isDeleted()).toList()));
        return userResponseDto;
    }

    // ✅ Get user by ID (cached by ID)
    //@Cacheable(value = "users", key = "#id")
    public UserResponseDto getUserById(ObjectId myId, String userName){
        User user = userToDoService.getUserByUserName(userName);
        if(user.getUserRoles().contains("ADMIN") && !user.getMyId().equals(myId)){
            User myUser = null;
            myUser = (User) redisTemplate.opsForValue().get(USER_REDIS_KEY+myId);
            if (myUser!=null){
                log.info("Reading the user from cache!");
                return getUser(myUser);
            }
            log.info("Reading the user from DB!");
            myUser = userRepository.findById(myId).orElse(null);
            if (myUser!=null){
                redisTemplate.opsForValue().set(USER_REDIS_KEY+myId, myUser, 30, TimeUnit.MINUTES);
                redisTemplate.opsForValue().set("User:"+myUser.getUsername(), myUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);
            }
            return getUser(myUser);
        }else if (!user.getMyId().equals(myId)){
            throw new AccessDeniedException("The id \" + myId " +
                    "+ \" does not belong to the current User with USER Role.");
        }
        else{
            return getUser(user);
        }
    }

    public User getUserById(ObjectId myId){
        User myUser = null;
        myUser = (User) redisTemplate.opsForValue().get(USER_REDIS_KEY+myId);
        if (myUser!=null){
            log.info("Reading the user from cache!");
            return myUser;
        }
        log.info("Reading the user from DB!");
        myUser = userRepository.findById(myId).orElse(null);
        if (myUser!=null){
            redisTemplate.opsForValue().set(USER_REDIS_KEY+myId, myUser, 30, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set("User:"+myUser.getUsername(), myUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);
        }
        return myUser;
    }

    // ✅ Update user → refresh cache
    //@CachePut(value = "users", key = "#user.myId")
    public UserResponseDto updateUser(ObjectId myId, UserUpdateDto newUser, String userName){
        User authenticatedUser = userToDoService.getUserByUserName(userName);
        User updatedUser = null;
        if (authenticatedUser.getUserRoles().contains("ADMIN")
                && !authenticatedUser.getMyId().equals(myId)){
            User user = getUserById(myId);
            if (user!=null){
                if (newUser.getUsername()!=null && !newUser.getUsername().equals(user.getUsername())){
                    user.setUsername(newUser.getUsername());
                } else if (newUser.getEmail()!=null && !newUser.getEmail().equals(user.getEmail())) {
                    user.setEmail(newUser.getEmail());
                } else if (newUser.getPassword()!=null && !newUser.getPassword().equals(user.getPassword())) {
                    user.setPassword(passwordEncoder.encode(newUser.getPassword()));
                }
                updatedUser = userRepository.save(user);
            }

            if (updatedUser!=null){
                // ✅ update Redis cache for this user
                redisTemplate.opsForValue().set(USER_REDIS_KEY + myId, updatedUser, 30, TimeUnit.MINUTES);

                redisTemplate.opsForValue().set("User:"+updatedUser.getUsername(), updatedUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);

                // ✅ also clear "all users" cache, since list changed
                redisTemplate.delete(USER_REDIS_KEY + "all");
            }
            return getUser(updatedUser);
        } else if (!authenticatedUser.getMyId().equals(myId)) {
            throw new AccessDeniedException("The id \" + myId " +
                    "+ \" does not belong to the current User with USER Role.");
        }else {
            if (authenticatedUser!=null){
                if (newUser.getUsername()!=null && !newUser.getUsername().equals(authenticatedUser.getUsername())){
                    authenticatedUser.setUsername(newUser.getUsername());
                } else if (newUser.getEmail()!=null && !newUser.getEmail().equals(authenticatedUser.getEmail())) {
                    authenticatedUser.setEmail(newUser.getEmail());
                } else if (newUser.getPassword()!=null && !newUser.getPassword().equals(authenticatedUser.getPassword())) {
                    authenticatedUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
                }
                updatedUser = userRepository.save(authenticatedUser);
            }

            if (updatedUser!=null){
                // ✅ update Redis cache for this user
                redisTemplate.opsForValue().set(USER_REDIS_KEY + myId, updatedUser, 30, TimeUnit.MINUTES);

                redisTemplate.opsForValue().set("User:"+updatedUser.getUsername(), updatedUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);

                // ✅ also clear "all users" cache, since list changed
                redisTemplate.delete(USER_REDIS_KEY + "all");
            }
            return getUser(authenticatedUser);
        }
    }

    // ✅ Delete user → evict cache
    //@CacheEvict(value = "users", key = "#id")
    /*@Transactional
    public void deleteUserById(ObjectId myId, String userName) throws Exception {
        User authenticatedUser = userToDoService.getUserByUserName(userName);
        if (authenticatedUser.getUserRoles().contains("ADMIN")
                && !authenticatedUser.getMyId().equals(myId)){
            User user = getUserById(myId);
            List<ToDo> toDoList = user.getTodoList();
            if (toDoList!=null && !toDoList.isEmpty()){
                for (ToDo toDo : toDoList) {
                    userToDoService.deleteToDo(toDo.getId(), user.getUsername());
                }
            }
            if (user!=null){
                userRepository.deleteById(myId);
                // ✅ remove from Redis cache
                redisTemplate.delete(USER_REDIS_KEY + myId);

                redisTemplate.delete("User:"+user.getUsername());

                // ✅ also clear "all users" cache
                redisTemplate.delete(USER_REDIS_KEY + "all");
            }
        } else if (!authenticatedUser.getMyId().equals(myId)) {
            throw new AccessDeniedException("The id \" + myId " +
                    "+ \" does not belong to the current User with USER Role.");
        }else{
            List<ToDo> toDoList = authenticatedUser.getTodoList();
            if (toDoList!=null && !toDoList.isEmpty()){
                for (ToDo toDo : toDoList) {
                    userToDoService.deleteToDo(toDo.getId(), authenticatedUser.getUsername());
                }
            }
            userRepository.deleteById(myId);
            // ✅ remove from Redis cache
            redisTemplate.delete(USER_REDIS_KEY + myId);
            redisTemplate.delete("User:"+authenticatedUser.getUsername());
            // ✅ also clear "all users" cache
            redisTemplate.delete(USER_REDIS_KEY + "all");
        }
    }*/

    @Transactional
    public void deleteUserById(ObjectId myId, String userName) throws Exception {
        User authenticatedUser = userToDoService.getUserByUserName(userName);
        if (authenticatedUser.getUserRoles().contains("ADMIN")
                && !authenticatedUser.getMyId().equals(myId)){
            User user = getUserById(myId);
            List<ToDo> toDoList = user.getTodoList();
            if (toDoList!=null && !toDoList.isEmpty()){
                userToDoService.hardDeleteToDo(toDoList);
            }
            if (user!=null){
                userRepository.deleteById(myId);
                // ✅ remove from Redis cache
                redisTemplate.delete(USER_REDIS_KEY + myId);

                redisTemplate.delete("User:"+user.getUsername());

                // ✅ also clear "all users" cache
                redisTemplate.delete(USER_REDIS_KEY + "all");
            }
        } else if (!authenticatedUser.getMyId().equals(myId)) {
            throw new AccessDeniedException("The id \" + myId " +
                    "+ \" does not belong to the current User with USER Role.");
        }else{
            List<ToDo> toDoList = authenticatedUser.getTodoList();
            if (toDoList!=null && !toDoList.isEmpty()){
                userToDoService.hardDeleteToDo(toDoList);
            }
            userRepository.deleteById(myId);
            // ✅ remove from Redis cache
            redisTemplate.delete(USER_REDIS_KEY + myId);
            redisTemplate.delete("User:"+authenticatedUser.getUsername());
            // ✅ also clear "all users" cache
            redisTemplate.delete(USER_REDIS_KEY + "all");
        }
    }

    public String getEncodedPassword(String password){
        return passwordEncoder.encode(password);
    }

    // ✅ When new user is created → add to cache
    //@CachePut(value = "users", key = "#result.myId")
    public UserResponseDto createUser(UserCreateDto user){
        UserResponseDto userDto = new UserResponseDto();
        user.setDate(LocalDate.now());
        String encodedPassword = getEncodedPassword(user.getPassword());
        user.setPassword(encodedPassword);
        if (user.getUserRoles() == null || user.getUserRoles().isEmpty()){
            List<String> userRole = new ArrayList<>();
            userRole.add("USER");
            user.setUserRoles(userRole);
            //user.getUserRoles().add("USER");
        }
        User aUser = new User();
        aUser.setUsername(user.getUsername());aUser.setPassword(user.getPassword());
        aUser.setEmail(user.getEmail());
        aUser.setCreationDate(user.getDate());
        aUser.setUserRoles(user.getUserRoles());
        User newUser = userRepository.save(aUser);
        if (newUser!=null){
            userDto.setId(newUser.getMyId().toHexString());
            userDto.setUsername(newUser.getUsername());
            userDto.setEmail(newUser.getEmail());
            userDto.setUserRoles(newUser.getUserRoles());
            userDto.setTodoList(userToDoService.getAllTodos(newUser.getTodoList()));
            redisTemplate.opsForValue().set(USER_REDIS_KEY+newUser.getMyId(), newUser, 30, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set("User:"+newUser.getUsername(), newUser.getMyId().toHexString(), 30, TimeUnit.MINUTES);
            redisTemplate.delete("User:all");
        }
        return userDto;
    }

    // ✅ Optional: clear "all users" cache after create/update/delete
    //@CacheEvict(value = "users", key = "'all'", allEntries = false)
    public void clearUserListCache() {
        // just clears the all-users cache
    }
}
