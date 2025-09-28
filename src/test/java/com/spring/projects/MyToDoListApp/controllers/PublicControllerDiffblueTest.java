package com.spring.projects.MyToDoListApp.controllers;

import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.projects.MyToDoListApp.dto.UserCreateDto;
import com.spring.projects.MyToDoListApp.dto.UserResponseDto;
import com.spring.projects.MyToDoListApp.services.UserService;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ContextConfiguration(classes = {PublicController.class})
@ExtendWith(SpringExtension.class)
class PublicControllerDiffblueTest {
    @Autowired
    private PublicController publicController;

    @MockitoBean
    private UserService userService;

    /**
     * Method under test: {@link PublicController#createUser(UserCreateDto)}
     */
    @Test
    void testCreateUser() throws Exception {
        when(userService.createUser(Mockito.<UserCreateDto>any())).thenReturn(new UserResponseDto());

        UserCreateDto userCreateDto = new UserCreateDto();
        userCreateDto.setDate(null);
        userCreateDto.setEmail("jane.doe@example.org");
        userCreateDto.setPassword("iloveyou");
        userCreateDto.setUserRoles(new ArrayList<>());
        userCreateDto.setUsername("janedoe");
        String content = (new ObjectMapper()).writeValueAsString(userCreateDto);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/create-user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);
        ResultActions actualPerformResult = MockMvcBuilders.standaloneSetup(publicController)
                .build()
                .perform(requestBuilder);
        actualPerformResult.andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"id\":null,\"username\":null,\"email\":null,\"userRoles\":null,\"todoList\":null}"));
    }
}
