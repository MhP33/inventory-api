package com.example.inventory;

import com.example.inventory.repository.RefreshTokenRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AuthFlowIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private MockMvc mockMvc;


    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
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

        String token = JsonPath.read(loginResponse, "$.accessToken");

        mockMvc.perform(get("/api/products")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

    }

    @Test
    void authLevelTest() throws Exception {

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

        String token = JsonPath.read(loginResponse, "$.accessToken");


        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"rolex" , "price" : 5000, "categoryId": 1, "quantity": 10}
                        """)).andExpect(status().isForbidden());
    }

    @Test
    void getWithNoHeader() throws Exception {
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
        assertEquals(1, userRepository.count());

    }

    @Test
    void userRegisterAndLoginTest() throws Exception {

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
                .andExpect(jsonPath("$.role").value("STAFF"))
                .andExpect(jsonPath("$.refreshToken").exists());

    }

    @Test
    void wrongPasswordTest() throws Exception {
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

    @Test
    void refreshTokenRotationTest() throws Exception {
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

        String token = JsonPath.read(loginResponse, "$.refreshToken");
        String body = """
                {"refreshToken" : "%s"}
                """.formatted(token);

        String newToken = mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();


        String accessToken = JsonPath.read(newToken, "$.accessToken");

        mockMvc.perform(get("/api/products")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());


        mockMvc.perform(post("/api/auth/refresh").
                        contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());


    }

    @Test
    void logoutTest() throws Exception {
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

        String token = JsonPath.read(loginResponse, "$.refreshToken");
        String body = """
                {"refreshToken" : "%s"}
                """.formatted(token);

        String newToken = mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();


        String token2 = JsonPath.read(newToken, "$.refreshToken");
        String body2 = """
                {"refreshToken" : "%s"}
                """.formatted(token2);
        mockMvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .content(body2))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(body2))
                .andExpect(status().isUnauthorized());

    }

    @Test
    void notValidRefreshToken() throws Exception {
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

        String token = JsonPath.read(loginResponse, "$.refreshToken");
        String body = """
                {"refreshToken" : "%s + 32"  }
                """.formatted(token);

        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());


    }


}
