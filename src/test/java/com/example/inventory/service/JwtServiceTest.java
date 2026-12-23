package com.example.inventory.service;

import com.example.inventory.entity.Role;
import com.example.inventory.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class JwtServiceTest {

    private JwtService jwtService;
    private String fakeToken;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("12345678912345678912345678912345", 900000L);
        fakeToken = jwtService.generateAccessToken("mamad", Role.ADMIN);
    }


    @Test
    void validTokenAdminRoleJwt() {

        assertTrue(jwtService.isValid(fakeToken));
        assertEquals("mamad", jwtService.extractUsername(fakeToken));
        assertEquals("ADMIN", jwtService.extractRole(fakeToken));

    }

    @Test
    void expiredTokenTest() {
        jwtService = new JwtService("12345678912345678912345678912345", -1000L);
        String fakeToken = jwtService.generateAccessToken("mamad", Role.ADMIN);
        assertFalse(jwtService.isValid(fakeToken));

    }

    @Test
    void notSameKeyTest() {
        JwtService jwtService1 = new JwtService("12345678912345678912345678912897", 90000000L);

        assertFalse(jwtService1.isValid(fakeToken));

    }

    @Test
    void antiHackForJwtTokenTest() {
        String changedToken = fakeToken + "s";
        assertFalse(jwtService.isValid(changedToken));
    }

    @Test
    void invalidInputJwtTest() {
        assertFalse(jwtService.isValid(null));
        assertFalse(jwtService.isValid("not.a.token"));
        assertFalse(jwtService.isValid(""));
        assertFalse(jwtService.isValid("isTokenValid:null"));

    }
}