package com.example.inventory;

import com.example.inventory.entity.*;
import com.example.inventory.repository.*;
import com.example.inventory.security.JwtService;
import org.aopalliance.aop.AspectException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class StockFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;


    @BeforeEach
    void cleanDatabase() {
        refreshTokenRepository.deleteAll();
        stockMovementRepository.deleteAll();
        productRepository.deleteAll();
        warehouseRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
        User userAdmin = new User();
        userAdmin.setUsername("admin");
        userAdmin.setRole(Role.ADMIN);
        userAdmin.setPasswordHash(passwordEncoder.encode("admin1234"));
        userRepository.save(userAdmin);
        User userStaff = new User();
        userStaff.setUsername("staff");
        userStaff.setRole(Role.STAFF);
        userStaff.setPasswordHash(passwordEncoder.encode("staff1234"));
        userRepository.save(userStaff);
    }

    @Test
    void inAndOut_validRequest_updatesStock() throws Exception {
        Category newCategory = new Category();
        newCategory.setName("salam");
        Category category = categoryRepository.save(newCategory);
        Product newProduct = new Product();
        newProduct.setName("citizen");
        newProduct.setQuantity(5);
        newProduct.setCategory(category);
        newProduct.setPrice(new BigDecimal(60));
        Product product = productRepository.save(newProduct);
        Warehouse newWarehouse = new Warehouse();
        newWarehouse.setName("pasdaran");
        newWarehouse.setLocation("tehran");
        Warehouse warehouse = warehouseRepository.save(newWarehouse);
        String body = """
                { "productId": %d , "warehouseId": %d, "type" : "IN", "amount" :10}
                """.formatted(product.getId(), warehouse.getId());
        String bodyOut = """
                { "productId": %d , "warehouseId": %d, "type" : "OUT", "amount" :3}
                """.formatted(product.getId(), warehouse.getId());
        String staffToken = jwtService.generateAccessToken("staff", Role.STAFF);

        mockMvc.perform(post("/api/stock-movements")
                .header("Authorization","Bearer " + staffToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andExpect(status().isCreated());

        mockMvc.perform(post("/api/stock-movements")
                .header("Authorization","Bearer " + staffToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyOut)).andExpect(status().isCreated());

        Product updatedProduct = productRepository.findById(product.getId())
                .orElseThrow(() -> new AspectException("product not found in database"));

        assertEquals(12, updatedProduct.getQuantity());
        assertEquals(2, stockMovementRepository.count());

    }

    @Test
    void outMovement_lowStock_returns409() throws Exception {
        Category newCategory = new Category();
        newCategory.setName("watches");
        Category category = categoryRepository.save(newCategory);
        Product newProduct = new Product();
        newProduct.setName("citizen");
        newProduct.setQuantity(12);
        newProduct.setCategory(category);
        newProduct.setPrice(new BigDecimal(60));
        Product product = productRepository.save(newProduct);
        Warehouse newWarehouse = new Warehouse();
        newWarehouse.setName("pasdaran");
        newWarehouse.setLocation("tehran");
        Warehouse warehouse = warehouseRepository.save(newWarehouse);
        String body = """
                { "productId": %d , "warehouseId": %d, "type" : "OUT", "amount" :100 }
                """.formatted(product.getId(), warehouse.getId());
        mockMvc.perform(post("/api/stock-movements")
                        .header("Authorization","Bearer "
                                + jwtService.generateAccessToken("staff", Role.STAFF))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());

        Product updatedProduct = productRepository.findById(product.getId())
                .orElseThrow(() -> new AspectException("product not found in database"));

        assertEquals(12, updatedProduct.getQuantity());
        assertEquals(0, stockMovementRepository.count());
    }


    @Test
    void createProduct_duplicateName_returns409() throws Exception {
        Category newCategory = new Category();
        newCategory.setName("watches");
        Category category = categoryRepository.save(newCategory);
        String body = """
                { "name": "rolex" , "price": 3000, "quantity" : 5 , "categoryId" : %d }
                """.formatted(category.getId());
        mockMvc.perform(post("/api/products")
                        .header("Authorization","Bearer " + jwtService.generateAccessToken("admin",Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/products")
                        .header("Authorization","Bearer " + jwtService.generateAccessToken("admin",Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());

        assertEquals(1, productRepository.count());

    }


    @Test
    void getMovements_byProductId_returnsOnlyItsOwn() throws Exception {
        Category newCategory = new Category();
        newCategory.setName("watches");
        Category category = categoryRepository.save(newCategory);
        Product newProduct = new Product();
        newProduct.setName("citizen");
        newProduct.setQuantity(12);
        newProduct.setCategory(category);
        newProduct.setPrice(new BigDecimal(60));
        Product product = productRepository.save(newProduct);
        Warehouse newWarehouse = new Warehouse();
        newWarehouse.setName("pasdaran");
        newWarehouse.setLocation("tehran");
        Warehouse warehouse = warehouseRepository.save(newWarehouse);
        Product newProduct2 = new Product();
        newProduct2.setName("rolex");
        newProduct2.setQuantity(10);
        newProduct2.setCategory(category);
        newProduct2.setPrice(new BigDecimal(3000));
        Product product2 = productRepository.save(newProduct2);
        String body = """
                { "productId": %d , "warehouseId": %d, "type" : "IN", "amount" :1 }
                """.formatted(product.getId(), warehouse.getId());
        String body2 = """
                { "productId": %d , "warehouseId": %d, "type" : "IN", "amount" :1 }
                """.formatted(product.getId(), warehouse.getId());
        String body3 = """
                { "productId": %d , "warehouseId": %d, "type" : "IN", "amount" :1 }
                """.formatted(product2.getId(), warehouse.getId());
        String body4 = """
                { "productId": %d , "warehouseId": %d, "type" : "IN", "amount" :1 }
                """.formatted(product2.getId(), warehouse.getId());

        mockMvc.perform(post("/api/stock-movements")
                        .header("Authorization","Bearer " + jwtService.generateAccessToken("staff",Role.STAFF))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/stock-movements")
                        .header("Authorization","Bearer " + jwtService.generateAccessToken("staff",Role.STAFF))
                        .contentType(MediaType.APPLICATION_JSON).content(body2))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/stock-movements")
                        .header("Authorization","Bearer " + jwtService.generateAccessToken("staff",Role.STAFF))
                        .contentType(MediaType.APPLICATION_JSON).content(body3))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/stock-movements")
                        .header("Authorization","Bearer " + jwtService.generateAccessToken("staff",Role.STAFF))
                        .contentType(MediaType.APPLICATION_JSON).content(body4))
                .andExpect(status().isCreated());


        mockMvc.perform(get("/api/stock-movements?productId=" + product2.getId())
                        .header("Authorization","Bearer " + jwtService.generateAccessToken("staff",Role.STAFF)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].productId").value(product2.getId()))
                .andExpect(jsonPath("$.content[1].productId").value(product2.getId()));

    }
}