package com.spring.projects.MyToDoListApp.controllers;

import com.spring.projects.MyToDoListApp.dto.ApiError;
import com.spring.projects.MyToDoListApp.dto.UserCreateDto;
import com.spring.projects.MyToDoListApp.dto.UserResponseDto;
import com.spring.projects.MyToDoListApp.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@Tag(name = "Public-APIs", description = "These are teh API endpoints which do not require JWT token")
@RestController
public class PublicController {
    @Autowired
    private UserService userService;

    @PostMapping("create-user")
    @Operation(summary = "Create a User", description = "This API endpoint takes a json and " +
            "converts it into User object, then creating a user just like sign up.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "500", description = "Server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> createUser(@RequestBody UserCreateDto userCreate){
        UserResponseDto myUser = userService.createUser(userCreate);
        if (myUser != null){
            return new ResponseEntity<>(myUser, HttpStatus.CREATED);
        }else {
            ApiError apiError = new ApiError();
            apiError.setCode("USER_CREATE_FAILED");
            apiError.setMessage("Unable to create user");
            apiError.setStatus(HttpStatus.BAD_REQUEST.value());
            apiError.setTimestamp(Instant.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
        }
    }
}
