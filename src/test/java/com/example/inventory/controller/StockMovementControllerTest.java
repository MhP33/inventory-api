package com.example.inventory.controller;
import com.example.inventory.security.CustomUserDetailsService;
import com.example.inventory.security.JwtService;
import com.example.inventory.security.SecurityConfig;
import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.entity.MovementType;
import com.example.inventory.exception.ProductNotFoundException;
import com.example.inventory.exception.StockLowException;
import com.example.inventory.exception.StockMovementNotFoundException;
import com.example.inventory.service.StockMovementService;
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
import java.time.LocalDateTime;
import java.util.List;

@WebMvcTest(StockMovementController.class)
@Import(SecurityConfig.class)
class StockMovementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StockMovementService stockMovementService;


    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;




    @Test
    @WithMockUser(roles = "STAFF")
    void postOkBody() throws Exception {

        when(stockMovementService.stockMovement(any(StockMovementRequest.class)))
                .thenReturn(new StockMovementResponse(3L, 1L, "watch", 2L, "pasdaran", MovementType.IN, 10, LocalDateTime.now()));


        mockMvc.perform(post("/api/stock-movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"productId":1, "warehouseId":2, "type":"IN" ,"amount":10}
                        """)).andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/stock-movements/3"))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.productName").value("watch"))
                .andExpect(jsonPath("$.type").value("IN"))
                .andExpect(jsonPath("$.amount").value(10));

    }


    @Test
    @WithMockUser(roles = "STAFF")
    void postBadInputAmount() throws Exception {

        mockMvc.perform(post("/api/stock-movements").contentType(MediaType.APPLICATION_JSON).content("""
                {"productId":1, "warehouseId":2, "type":"IN" ,"amount":0}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.amount").exists());
        verify(stockMovementService, never()).stockMovement(any());

    }

    @Test
    @WithMockUser(roles = "STAFF")
    void postBadInputProductIdNotExsits() throws Exception {

        mockMvc.perform(post("/api/stock-movements").contentType(MediaType.APPLICATION_JSON).content("""
                        { "warehouseId":2, "type":"IN" ,"amount":10}
                        """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.productId").exists());

        verify(stockMovementService, never()).stockMovement(any());
    }


    @Test
    @WithMockUser(roles = "STAFF")
    void postBadInputTypeInvalid() throws Exception {
        mockMvc.perform(post("/api/stock-movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"productId":1, "warehouseId":2, "type":"XYZ", "amount":5 }
                        """)).andExpect(status().isBadRequest());

        verify(stockMovementService, never()).stockMovement(any());

    }

    @Test
    @WithMockUser(roles = "STAFF")
    void postValidButStockLow() throws Exception {

        when(stockMovementService.stockMovement(any(StockMovementRequest.class)))
                .thenThrow(new StockLowException(10, 15));

        mockMvc.perform(post("/api/stock-movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":1, "warehouseId":2, "type":"OUT", "amount":15 }
                                """)).andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("stock is lower")));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void postValidProductNotFound() throws Exception {
        when(stockMovementService.stockMovement(any(StockMovementRequest.class)))
                .thenThrow(new ProductNotFoundException(1L));

        mockMvc.perform(post("/api/stock-movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":1, "warehouseId":2, "type":"OUT", "amount":15 }
                                """)).andDo(print())
                .andExpect(status().isNotFound());

    }

    @Test
    @WithMockUser(roles = "STAFF")
    void getIdIsAvailable() throws Exception {
        when(stockMovementService.findById(3L))
                .thenReturn(new StockMovementResponse(3L, 2L, "smartWatch", 4L, "pasdaran", MovementType.IN, 5, LocalDateTime.now()));

        mockMvc.perform(get("/api/stock-movements/3"))
                .andExpect(status().isOk()).andDo(print())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.productId").value(2))
                .andExpect(jsonPath("$.productName").value("smartWatch"))
                .andExpect(jsonPath("$.warehouseId").value(4))
                .andExpect(jsonPath("$.warehouseName").value("pasdaran"))
                .andExpect(jsonPath("$.type").value("IN"))
                .andExpect(jsonPath("$.amount").value(5));

    }

    @Test
    @WithMockUser(roles = "STAFF")
    void getIdInvalidId() throws Exception {
        when(stockMovementService.findById(3L))
                .thenThrow(new StockMovementNotFoundException(3L));

        mockMvc.perform(get("/api/stock-movements/3"))
                .andExpect(status().isNotFound());

    }

    @Test
    @WithMockUser(roles = "STAFF")
    void getAllTest() throws Exception {
        when(stockMovementService.findAll(1L, 0, 1))
                .thenReturn(new PageImpl<>(List.of(new StockMovementResponse(3L, 1L, "smartWatch", 4L, "pasdaran", MovementType.IN, 5, LocalDateTime.now()))));

        mockMvc.perform(get("/api/stock-movements?productId=1&page=0&size=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(3))
                .andExpect(jsonPath("$.content[0].productId").value(1))
                .andExpect(jsonPath("$.content[0].productName").value("smartWatch"))
                .andExpect(jsonPath("$.content[0].warehouseId").value(4))
                .andExpect(jsonPath("$.content[0].warehouseName").value("pasdaran"))
                .andExpect(jsonPath("$.content[0].type").value("IN"))
                .andExpect(jsonPath("$.content[0].amount").value(5));
        verify(stockMovementService, times(1)).findAll(1L, 0, 1);

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteTest() throws Exception {

        mockMvc.perform(delete("/api/stock-movements/1"))
                .andExpect(status().isMethodNotAllowed());

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void putTest() throws Exception {

        mockMvc.perform(put("/api/stock-movements/1"))
                .andExpect(status().isMethodNotAllowed());

    }

    @Test
    void unAuthorisedGetRequest()throws Exception{

        mockMvc.perform(get("/api/stock-movements/3"))
                .andExpect(status().isUnauthorized());

        verify(stockMovementService,never()).findById(any());
    }


    @Test
    void unAuthorisedPostRequest() throws Exception{

        mockMvc.perform(post("/api/stock-movements")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        { "warehouseId":2, "type":"IN" ,"amount":10}
                        """)).andExpect(status().isUnauthorized());

        verify(stockMovementService,never()).stockMovement(any());


    }

}

