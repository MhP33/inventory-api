package com.example.inventory.dto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoryRequestTest {
    @Test
    void constructor_trimName_whenNameHasSpaces(){

        CategoryRequest categoryRequest = new CategoryRequest("  Laptop     ");

        assertEquals("Laptop", categoryRequest.name());
    }

}