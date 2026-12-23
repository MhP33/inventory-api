package com.example.inventory.controller;

import com.example.inventory.security.CustomUserDetailsService;
import com.example.inventory.security.JwtService;
import com.example.inventory.security.SecurityConfig;
import com.example.inventory.dto.CategoryRequest;
import com.example.inventory.dto.CategoryResponse;
import com.example.inventory.exception.CategoryNotFoundException;
import com.example.inventory.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;


@WebMvcTest(CategoryController.class)
@Import(SecurityConfig.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "STAFF")
    void findByIdTest() throws Exception {
        CategoryResponse response = new CategoryResponse("test", 1L, true);
        when(categoryService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("test"));

    }

    @Test
    @WithMockUser(roles = "STAFF")
    void findByIdNotExists() throws Exception {
        when(categoryService.findById(99L)).thenThrow(new CategoryNotFoundException(99L));
        mockMvc.perform(get("/api/categories/99")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postTest() throws Exception {
        when(categoryService.createCategory(any(CategoryRequest.class)))
                .thenReturn(new CategoryResponse("watches", 5L, true));

        mockMvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content("""
                 { "name":"watches" }
                """)).andExpect(status().isCreated()).andExpect(header().string("Location", "/api/categories/5"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postTestButInvalidInput() throws Exception {

        mockMvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content("""
                         { "name":" " }
                        """)).andExpect(status().isBadRequest()).andDo(print())
                .andExpect(jsonPath("$.fieldErrors.name", containsString("Name")));


        verify(categoryService, never()).createCategory(any());

    }

    @Test
    @WithMockUser(roles = "STAFF")
    void getTestPage() throws Exception {
        when(categoryService.findAll(1, 5)).thenReturn(new PageImpl<>(List.of(new CategoryResponse("watches", 5L, true))));

        mockMvc.perform(get("/api/categories?page=1&size=5"))
                .andExpect(status().isOk()).andDo(print())
                .andExpect(jsonPath("$.content[0].name").value("watches"))
                .andExpect(jsonPath("$.content[0].id").value(5))
                .andExpect(jsonPath("$.content[0].active").value(true));

        verify(categoryService, times(1)).findAll(1, 5);

    }

    @Test
    void unAuthorisedGetRequestTest() throws Exception {

        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isUnauthorized());

        verify(categoryService, never()).findById(1L);

    }

    @Test
    @WithMockUser(roles = "STAFF")
    void userNotAllowedToPostTest() throws Exception {

        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name":"iot"}
                        """)).andExpect(status().isForbidden());

        verify(categoryService, never()).createCategory(any());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void userNotAllowedToDeleteTest() throws Exception {

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isForbidden());

        verify(categoryService, never()).deleteCategory(any());
    }


}