package com.spring.projects.MyToDoListApp.controllers;

import com.spring.projects.MyToDoListApp.dto.*;
import com.spring.projects.MyToDoListApp.entities.ToDo;
import com.spring.projects.MyToDoListApp.services.ToDoService;
import com.spring.projects.MyToDoListApp.services.UserToDoService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "secured", description = "Protected endpoints (require JWT)")
@RestController
@RequestMapping("/ToDo")
@Slf4j
public class ToDoController {
    @Autowired
    private ToDoService toDoService;

    @Autowired
    private UserToDoService userToDoService;

    @GetMapping
    @Operation(summary = "Get all ToDos", description = "This function will first check" +
            " the authenticated user and then returns all todos of that user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get All ToDos of authenticated user",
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
    public ResponseEntity<?> getAllToDos() throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            List<ToDoResponseDto> todoList = toDoService.getAllToDos(userName);
            ListTodosDto listTodosDto = new ListTodosDto(todoList);
            return new ResponseEntity<>(listTodosDto, HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Get All Todos Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @GetMapping("{myId}")
    @Operation(summary = "Get a ToDo by its id", description = "This function will first check" +
            " the authenticated user and then returns the particular todo of that user if the " +
            "id is matched.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get the ToDo by its id",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ToDoResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "ToDo not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> getToDoById(@Parameter(description = "ID of the item", required = true,
            schema = @Schema(type = "string", example = "123")) @PathVariable String myId)
            throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            ToDoResponseDto myToDo = toDoService.getToDoById(new ObjectId(myId), userName);
            return new ResponseEntity<>(myToDo, HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Get Todo by id Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @PutMapping("{myId}")
    @Operation(summary = "Update a ToDo by its id", description = "This function will first check" +
            " the authenticated user and then updates the particular todo of that user if the " +
            "id is matched.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Update a ToDo by its id",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UpdatedToDoResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "ToDo not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> updateToDoById(@Parameter(description = "ID of the item",
            required = true, schema = @Schema(type = "string", example = "123"))
                                                @PathVariable String myId,
                                            @Parameter(description = "Updated TODO body",
                                                    required = true) @RequestBody ToDoUpdateDto
                                                    newToDo)
            throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            UpdatedToDoResponseDto myToDo = toDoService.updateToDoById(new ObjectId(myId), newToDo, userName);
            return new ResponseEntity<>(myToDo, HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Update Todo by id Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @DeleteMapping("{myId}")
    @Operation(summary = "Delete a ToDo by its id", description = "This function will first check" +
            " the authenticated user and then deletes the particular todo of that user if the " +
            "id is matched.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Delete a ToDo by its id",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "ToDo not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> deleteToDo(@Parameter(description = "ID of the item",
            required = true, schema = @Schema(type = "string", example = "123"))
                                            @PathVariable String myId) throws Exception {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        try {
            userToDoService.deleteToDo(new ObjectId(myId), userName);
            ResponseDto responseDto = new ResponseDto();
            responseDto.setMessage("ToDo is deleted successfully!");
            responseDto.setStatus(HttpStatus.OK.value());
            responseDto.setTimestamp(Instant.now());
            return new ResponseEntity<>(responseDto, HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Delete todo by id Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @PostMapping
    @Operation(summary = "Create a ToDo", description = "This function will first check" +
            " the authenticated user and then create a todo for that user if the ")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Create a new ToDo",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = NewToDoResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "ToDo not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> createToDo(@Parameter(description = "New ToDo body", required = true)
                                            @RequestBody ToDoCreateDto todoItem) throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            NewToDoResponseDto newToDo = toDoService.createToDo(todoItem, userName);
            return new ResponseEntity<>(newToDo, HttpStatus.CREATED);
        } catch (Exception ex) {
            ApiError apiError = new ApiError();
            apiError.setCode("Creating todo Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @PatchMapping("toggle/{myId}")
    @Operation(summary = "Toggle a ToDo by its id", description = "This function will first check" +
            " the authenticated user and then toggles the completion status of a " +
            "particular todo of that user if the id is matched.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Toggle the completion status of a ToDo",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ToDoResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "ToDo not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> toggleToDoCompletion(@Parameter(description = "ID of the item",
            required = true, schema = @Schema(type = "string", example = "123"))
                                                      @PathVariable String myId) throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            ToDoResponseDto newToDo = toDoService.toggleToDo(new ObjectId(myId), userName);
            return new ResponseEntity<>(newToDo, HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Toggle todo Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @GetMapping("completed")
    @Operation(summary = "Get all ToDos by their completion status", description = "This API " +
            "endpoint is going to list down all todos of authenticated user which are completed.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get All ToDos by their completion status",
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
    public ResponseEntity<?> getToDoByCompletionStatus() throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            List<ToDoResponseDto> completedToDoList = toDoService.getToDosByCompletionStatus(userName);
            ListTodosDto todosDto = new ListTodosDto(completedToDoList);
            return new ResponseEntity<>(todosDto, HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Get All todos by completion status Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @GetMapping("sorted-date")
    @Operation(summary = "Get all ToDos by their created date sorted", description = "This API " +
            "endpoint is going to list down all todos of authenticated user which are sorted " +
            "by their creation date.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get All ToDos sorted by their " +
                    "creation date",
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
    public ResponseEntity<?> getToDoSortedByDate() throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            List<ToDoResponseDto> sortedDateToDoList = toDoService.getTodosSortedByDate(userName);
            ListTodosDto listTodosDto = new ListTodosDto(sortedDateToDoList);
            return new ResponseEntity<>(listTodosDto, HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Get all todos by sorted creation date Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @GetMapping("search-title")
    @Operation(summary = "Get all ToDos by their title", description = "This API " +
            "endpoint is going to list down all todos of authenticated user which contains " +
            "the title value given with request parameter.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get All ToDos by the title keyword",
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
    public ResponseEntity<?> getToDoByTitle(@Parameter(description = "Title keyword to search for",
            required = true) @RequestParam String title) throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            List<ToDoResponseDto> titleToDoList = toDoService.getTodosByTitle(title, userName);
            return new ResponseEntity<>(new ListTodosDto(titleToDoList), HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Get all todos by the title keyword Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @GetMapping("search-by-date")
    @Operation(summary = "Get all ToDos between a date range", description = "This API " +
            "endpoint is going to list down all todos of authenticated user which are " +
            "created in between given date range.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get All ToDos by the date range",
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
    public ResponseEntity<?> getToDoBetweenDate(
            @Parameter(description = "Start Date", required = true)
            @RequestParam LocalDate startDate,
            @Parameter(description = "End Date", required = true)
            @RequestParam LocalDate endDate) throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            List<ToDoResponseDto> todoListBetweenDates = toDoService.getToDosBetweenDates(startDate,
                    endDate, userName);
            return new ResponseEntity<>(new ListTodosDto(todoListBetweenDates), HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Get all todos between a date range Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @GetMapping("show-todos-per-page")
    @Operation(summary = "Get limited todos per page number", description = "This API " +
            "endpoint is going to list down the todos of authenticated user as per the " +
            "page number given.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get All ToDos per page number",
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
    public ResponseEntity<?> getPaginatedToDos(@Parameter(description = "Page Id",
            required = true, example = "10") @RequestParam int page) throws Exception {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            List<ToDoResponseDto> allTodosPerPage = toDoService.getAllTodosPerPage(page, userName);
            return new ResponseEntity<>(new ListTodosDto(allTodosPerPage), HttpStatus.OK);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ApiError apiError = new ApiError();
            apiError.setCode("Get all todos per page Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @PatchMapping("/restore/{myId}")
    @Operation(summary = "Restore a ToDo", description = "This function will first check" +
            " the authenticated user and then restore a todo only if the logged in user is a admin.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Restoration of a ToDo",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ToDoResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "ToDo not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> restoreTodo(@Parameter(description = "ID of the item",
            required = true, schema = @Schema(type = "string", example = "123"))
                                             @PathVariable String myId){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            ToDoResponseDto toDoDto = toDoService.restoreTodo(new ObjectId(myId), userName);
            return new ResponseEntity<>(toDoDto, HttpStatus.OK);
        }catch (Exception ex){
            ApiError apiError = new ApiError();
            apiError.setCode("Restoration of todo Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }

    @GetMapping("/archeived")
    @Operation(summary = "Listing archeived ToDos", description = "This function will first check" +
            " the authenticated user and then list down archeived  todos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of archeived ToDos",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ListTodosDto.class))),
            @ApiResponse(responseCode = "404", description = "ToDo not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "400", description = "Bad Request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User is forbidden",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> getArcheivedToDos(){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            List<ToDoResponseDto> toDoDtoList = toDoService.getListArcheivedTodos(userName);
            return ResponseEntity.status(HttpStatus.OK).body(new ListTodosDto(toDoDtoList));
        }catch (Exception ex){
            ApiError apiError = new ApiError();
            apiError.setCode("Listing archeived todo Operation Failed!");
            apiError.setMessage(ex.getMessage());
            apiError.setTimestamp(Instant.now());
            if (ex.getClass().equals(BadCredentialsException.class)) {
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            } else if (ex.getMessage().equals(AccessDeniedException.class)) {
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else {
                apiError.setStatus(HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
            }
        }
    }
}
