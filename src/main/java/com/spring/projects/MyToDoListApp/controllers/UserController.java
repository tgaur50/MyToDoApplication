package com.spring.projects.MyToDoListApp.controllers;

import com.spring.projects.MyToDoListApp.dto.*;
import com.spring.projects.MyToDoListApp.entities.ToDo;
import com.spring.projects.MyToDoListApp.entities.User;
import com.spring.projects.MyToDoListApp.services.ToDoService;
import com.spring.projects.MyToDoListApp.services.UserService;
import com.spring.projects.MyToDoListApp.services.UserToDoService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "secured", description = "Protected endpoints (require JWT)")
@RestController
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private UserToDoService userToDoService;

    @Value("${spring.api.url}")
    private String EXTERNAL_API_URL;

    @GetMapping("/users")
    @Operation(summary = "Get All Users", description = "This API endpoint is going to list " +
            "down all Users.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get All Users, can be done only " +
                    "by ADMIN user", content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ListUsersDto.class))),
            @ApiResponse(responseCode = "404", description = "Users not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> getAllUsers(){
        try {
            List<UserResponseDto> usersList = userToDoService.getAllUsers();
            ListUsersDto listUsersDto = new ListUsersDto(usersList);
            return new ResponseEntity<>(listUsersDto, HttpStatus.OK);
        }catch (Exception ex){
            ApiError apiError = new ApiError();
            apiError.setCode("List Users Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setStatus(HttpStatus.NOT_FOUND.value());
            apiError.setTimestamp(Instant.now());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
        }
    }

    @GetMapping("/User/{myId}")
    @Operation(summary = "Get an User by its id", description = "This API endpoint is going to " +
            "return an User if its id found.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get the Users by its id",
                    content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Users not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Invalid User ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> getUserById(@Parameter(description = "ID of the item", required = true,
            schema = @Schema(type = "string", example = "123")) @PathVariable("myId") String myId){
        ObjectId objId = new ObjectId(myId);
        try{
            Authentication authentication = SecurityContextHolder.getContext()
                    .getAuthentication();
            String userName = authentication.getName();
            UserResponseDto user = userService.getUserById(objId, userName);
            return new ResponseEntity<>(user, HttpStatus.OK);
        }catch (Exception ex){
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Get User by its id Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)){
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            }else{
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @PutMapping("/User/{myId}")
    @Operation(summary = "Update an User by its id", description = "This API endpoint is going to " +
            "update an User if its id found.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Update the user by its id",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Users not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Invalid User ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> updateUser(@Parameter(description = "ID of the item", required = true,
            schema = @Schema(type = "string", example = "123")) @PathVariable String myId,
                                        @Parameter(description = "Updated User Body",
                                                required = true) @RequestBody UserUpdateDto newUser){
        try{
            ObjectId myUserObjectId = new ObjectId(myId);
            Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();
            String userName = authentication.getName();
            UserResponseDto userResponseDto = userService.updateUser(myUserObjectId, newUser, userName);
            return new ResponseEntity<>(userResponseDto, HttpStatus.OK);
        }catch (Exception ex){
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("User Update Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)){
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            }else{
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @DeleteMapping("/User/{myId}")
    @Operation(summary = "Delete an User by its id", description = "This API endpoint is going to " +
            "delete an User and its all todos if its id is found.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Delete the user by its id",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Users not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Invalid User ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> deleteById(@Parameter(description = "ID of the item", required = true,
            schema = @Schema(type = "string", example = "123")) @PathVariable String myId)
            throws Exception {
        try{
            ObjectId myUserObjectId = new ObjectId(myId);
            Authentication authentication = SecurityContextHolder.getContext()
                    .getAuthentication();
            String userName = authentication.getName();
            userService.deleteUserById(myUserObjectId, userName);
            ResponseDto responseDto = new ResponseDto();
            responseDto.setMessage("User is Deleted Successfully!");
            responseDto.setStatus(HttpStatus.OK.value());
            responseDto.setTimestamp(Instant.now());
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        }catch (Exception ex){
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Delete a user by its id Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)){
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            }else{
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @PostMapping("/users/import-external-todo")
    @Operation(summary = "Create bulk todos", description = "This API endpoint is going to " +
            "create bulk todos for the authenticated User.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get the bulk todos created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ListTodosDto.class))),
            @ApiResponse(responseCode = "404", description = "ToDos not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> createBulkExternalToDos() throws Exception {
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            ResponseEntity<?> responseEntity = restTemplate.exchange(EXTERNAL_API_URL,
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<ExternalTodos>>() {});
            List<ExternalTodos> listOfExternalTodos =
                    (List<ExternalTodos>) responseEntity.getBody();
            List<ToDoResponseDto> allTodosList = userToDoService.createBulkToDos(listOfExternalTodos,
                    userName);
            ListTodosDto listTodosDto = new ListTodosDto(allTodosList);
            return new ResponseEntity<>(listTodosDto, HttpStatus.OK);
        }catch (Exception ex){
            ApiError apiError = new ApiError();
            apiError.setCode("Bulk todo creation Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)){
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            }else{
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }
}
