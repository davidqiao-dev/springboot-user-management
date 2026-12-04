package com.qiao.usermanagement.controller;

import com.jayway.jsonpath.JsonPath;
import com.qiao.usermanagement.dto.UserCreateReq;
import com.qiao.usermanagement.dto.UserResponse;
import com.qiao.usermanagement.dto.UserUpdateReq;
import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.exception.UserNotFoundException;
import com.qiao.usermanagement.mapper.UserMapper;
import com.qiao.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private UserEntity userEntity;

    private UserResponse userResponse;

    private UserCreateReq userRequest;

    private void setRequest() {
        if (userRequest == null) {
            userRequest = new UserCreateReq("Alice"
                    , "alice" + System.nanoTime() + "@test.com"
                    , "13866668888"
                    , 29
            );
        }
    }

    private void createUser() throws Exception {
        setRequest();
        if (userRepository.existsByEmail(userRequest.email())) {
            userEntity = userRepository.findByEmail(userRequest.email())
                    .orElseThrow(() -> new UserNotFoundException(userRequest.email()))
            ;
            userResponse = UserMapper.toResponse(userEntity);
        }

        if (userResponse == null) {
            UserEntity userEntity = UserMapper.toEntity(userRequest);
            userResponse = UserMapper.toResponse(userRepository.save(userEntity));
        }

    }

    @AfterEach
    void tearDown() {

        if (userResponse != null) {

            userRepository.deleteById(userResponse.id());

        }
    }

    @Test
    void testGetUser() throws Exception {
        createUser();
        mockMvc.perform(
                        get("/users/" + userResponse.id())
                                .with(user("admin"))
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(userResponse.id()))
                .andExpect(jsonPath("$.data.name").value(userResponse.name()))
                .andExpect(jsonPath("$.data.email").value(userResponse.email()))
                .andExpect(jsonPath("$.data.mobile").value(userResponse.mobile()))
                .andExpect(jsonPath("$.data.age").value(userResponse.age()))
        ;

    }

    @Test
    void testCreateUser() throws Exception {
        setRequest();
        mockMvc.perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userRequest))
                                .with(user("admin").roles("ADMIN"))

                )
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.data.name").value(userRequest.name()))
                .andExpect(jsonPath("$.data.email").value(userRequest.email()))
                .andExpect(jsonPath("$.data.mobile").value(userRequest.mobile()))
                .andExpect(jsonPath("$.data.age").value(userRequest.age()))
                .andExpect(jsonPath("$.data.id").exists())
                .andDo(result -> {
                            String body = result.getResponse().getContentAsString();
                            Long id = JsonPath.parse(body).read("$.data.id", Long.class);
                            userRepository.deleteById(id);
                        }

                )
        ;
    }

    @Test
    void testUpdateUser() throws Exception {
        createUser();
        long now = System.nanoTime();
        int age = ThreadLocalRandom.current().nextInt(18, 80);

        UserUpdateReq userRequest = new UserUpdateReq(
                "Update"
                , "update" + now + "@test.com"
                , "13866668888"
                , age);

        String requestBody = objectMapper.writeValueAsString(userRequest);

        mockMvc.perform(
                        put("/users/" + userResponse.id())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                                .with(user("admin").roles("ADMIN"))


                )

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(userResponse.id()))
                .andExpect(jsonPath("$.data.name").value(userRequest.name()))
                .andExpect(jsonPath("$.data.email").value(userRequest.email()))
                .andExpect(jsonPath("$.data.mobile").value(userRequest.mobile()))
                .andExpect(jsonPath("$.data.age").value(age))
        ;
    }

    @Test
    void testDeleteUser() throws Exception {
        createUser();
        mockMvc.perform(
                        delete("/users/" + userResponse.id())
                                .with(user("admin").roles("ADMIN"))

                )
                .andExpect(status().isNoContent())
        ;
    }

    @Test
    void shouldFailValidation() throws Exception {

        setRequest();
        userRequest = new UserCreateReq(
                ""
                , userRequest.email()
                , userRequest.mobile()
                , userRequest.age()
        );

        mockMvc.perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userRequest))
                                .with(user("admin"))


                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetUsers() throws Exception {
        mockMvc.perform(
                        get("/users")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.[0]").exists())
        ;
    }

    @Test
    void shouldGetPagedUsers() throws Exception {
        mockMvc.perform(
                        get("/users")
                                .param("page", "0")
                                .param("size", "5")
                                .with(user("admin"))

                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content")
                        .exists()
                )
                .andExpect(jsonPath("$.data.number")
                        .value(0)
                )
        ;
    }
}
