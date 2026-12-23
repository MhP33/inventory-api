package com.example.inventory;

import com.example.inventory.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AuthFlowIntegrationTest {

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private MockMvc mockMvc;


    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void registerUserFlowTest() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username" : "kevin",
                                "password" : "kevin1111"}
                                """))
                .andExpect(status().isCreated());


        String loginResponse = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                               {"username" : "kevin",
                                "password" : "kevin1111"}
                              """))
                        .andExpect(status().isOk())
                                .andReturn()
                                        .getResponse()
                                                .getContentAsString();

        String token = JsonPath.read(loginResponse , "$.accessToken");

        mockMvc.perform(get("/api/products")
                        .header("Authorization","Bearer " + token))
                .andExpect(status().isOk());

    }
    @Test
    void authLevelTest()throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username" : "kevin",
                                "password" : "kevin1111"}
                                """))
                .andExpect(status().isCreated());

      String loginResponse =  mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {"username" : "kevin",
                                "password" : "kevin1111"}
                                """))
                        .andExpect(status().isOk())
                                .andReturn()
                                        .getResponse()
                                                .getContentAsString();

        String token = JsonPath.read( loginResponse ,"$.accessToken");


        mockMvc.perform(post("/api/products")
                        .header("Authorization" ,"Bearer "+ token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"rolex" , "price" : 5000, "categoryId": 1, "quantity": 10}
                        """)).andExpect(status().isForbidden());
    }

    @Test
            void getWithNoHeader()throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username" : "kevin",
                                "password" : "kevin1111"}
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());


    }

    @Test
    void repeatedUsernameTest() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username" : "kevin",
                                "password" : "kevin1111"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username" : "kevin",
                                "password" : "kevin2222"}
                                """))
                .andExpect(status().isConflict());
        assertEquals(1,userRepository.count());

    }

    @Test
    void userRegisterAndLoginTest() throws Exception{

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username" : "kevin",
                                "password" : "kevin1111"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content("""
                                {"username" : "kevin",
                                "password" : "kevin1111"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.username").value("kevin"))
                .andExpect(jsonPath("$.role").value("STAFF"));

    }

    @Test
    void wrongPasswordTest ()throws Exception{
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username" : "kevin",
                                "password" : "kevin1111"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                      {"username" : "kevin",
                      "password" : "kevinwrongpass"}
                     
                     """)).andExpect(status().isUnauthorized());


    }


}
