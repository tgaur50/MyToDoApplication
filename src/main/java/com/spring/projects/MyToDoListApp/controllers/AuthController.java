package com.spring.projects.MyToDoListApp.controllers;

import com.spring.projects.MyToDoListApp.dto.*;
import com.spring.projects.MyToDoListApp.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.SignatureException;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Tag(name = "Public-APIs", description = "These are teh API endpoints which do not require JWT token")
@RestController
@RequestMapping("/api/auth/")
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, RedisTemplate<String, Object> redisTemplate) {
    }

    @PostMapping("refresh")
    @Operation(summary="Refresh the JWT token", description = "This function will take a " +
            "Refresh Token as a JSON and will generate a JWT token by checking validity of " +
            "refresh token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Auto Login Successful!",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid Refresh Token!",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Expired Refresh Token",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> refreshToken(@Parameter(description = "Refresh Token", required = true)
                                              @RequestBody RefreshTokenDto refreshTokenDto){
        try {
            String refresh = refreshTokenDto.getRefreshToken();
            String accessToken = "";
            if (!jwtUtil.isTokenExpired(refresh)) {
                String username = jwtUtil.extractUsername(refresh);
                boolean isMatch = refresh.equals(redisTemplate.opsForValue().get("Refresh:" + username));
                if (isMatch) {
                    accessToken = jwtUtil.generateAccessToken(username);
                    LoginResponse loginResponse = new LoginResponse(accessToken, refresh);
                    return new ResponseEntity<>(loginResponse, HttpStatus.OK);
                } else {
                    throw new SignatureException("Invalid Token!");
                }
            } else {
                throw new SignatureException("Refresh Token Expired!");
            }
        }catch (Exception ex){
            ApiError apiError = new ApiError();
            apiError.setCode("Auto Login Failed!");
            if (ex.getMessage().equals("Refresh Token Expired!")){
                apiError.setMessage(ex.getMessage());
                apiError.setStatus(HttpStatus.FORBIDDEN.value());
                apiError.setTimestamp(Instant.now());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiError);
            } else if (ex.getMessage().equals("Invalid Token!")) {
                apiError.setMessage("Refresh Token does not match!");
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                apiError.setTimestamp(Instant.now());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            }else {
                apiError.setMessage(ex.getMessage());
                apiError.setStatus(HttpStatus.BAD_REQUEST.value());
                apiError.setTimestamp(Instant.now());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
            }
        }
    }

    @PostMapping("login")
    @Operation(summary = "Login user", description = "This function takes username and " +
            "password and then generate a JWT token along with a refresh token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "400", description = "Login Failed! Invalid Credentials",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> login(@Parameter(description = "User Credentials", required = true)
                                       @RequestBody UserDto user){
        try {
            Authentication authentication = authenticationManager.authenticate(new
                    UsernamePasswordAuthenticationToken(user.getUsername(),
                    user.getPassword()));
            String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());
            redisTemplate.delete("Refresh:" + user.getUsername());
            redisTemplate.opsForValue().set("Refresh:" + user.getUsername(), refreshToken,
                    7, TimeUnit.DAYS);
            String accessToken = jwtUtil.generateAccessToken(user.getUsername());
            LoginResponse authResponse = new LoginResponse(accessToken, refreshToken);
            return new ResponseEntity<>(authResponse, HttpStatus.OK);
        }catch (BadCredentialsException ex){
            ApiError apiError = new ApiError();
            apiError.setCode("Login Failed");
            apiError.setMessage("Login is failed due to invalid credentials!");
            apiError.setStatus(HttpStatus.BAD_REQUEST.value());
            apiError.setTimestamp(Instant.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
        }
    }

    @PostMapping("logout")
    @Operation(summary = "Logout the user", description = "This API endpoint is to logout the " +
            "user and delete it from cache.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logout Successful!",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Logout Failed!",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<?> logout(@Parameter(description = "Refresh Token", required = true)
                                        @RequestBody RefreshTokenDto refreshTokenDto){
        try{
            String refresh = refreshTokenDto.getRefreshToken();
            String username = jwtUtil.extractUsername(refresh);
            redisTemplate.delete("Refresh:"+username);
            ResponseDto responseDto = new ResponseDto();
            responseDto.setMessage("Logout Successful!");
            responseDto.setStatus(HttpStatus.OK.value());
            responseDto.setTimestamp(Instant.now());
            return ResponseEntity.status(HttpStatus.OK).body(responseDto);
        }catch (Exception ex){
            ApiError apiError = new ApiError();
            apiError.setCode("Logout Failed!");
            apiError.setMessage("Invalid Refresh Token!");
            apiError.setStatus(HttpStatus.BAD_REQUEST.value());
            apiError.setTimestamp(Instant.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
        }
    }
}
