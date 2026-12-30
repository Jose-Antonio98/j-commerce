package dev.jose.jcommerce.cart;

import dev.jose.jcommerce.auth.dto.LoginRequest;
import dev.jose.jcommerce.auth.service.AuthService;
import dev.jose.jcommerce.cart.domain.CartItem;
import dev.jose.jcommerce.cart.repository.CartItemRepository;
import dev.jose.jcommerce.cart.repository.CartRepository;
import dev.jose.jcommerce.catalog.domain.Category;
import dev.jose.jcommerce.catalog.domain.Product;
import dev.jose.jcommerce.catalog.repository.CategoryRepository;
import dev.jose.jcommerce.catalog.repository.ProductRepository;
import dev.jose.jcommerce.users.domain.User;
import dev.jose.jcommerce.users.domain.enums.Role;
import dev.jose.jcommerce.users.repository.UserRepository;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest(properties = {
        "app.security.jwt.secret-base64=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
        "app.security.jwt.access-token-ttl=15m",
        "spring.docker.compose.enabled=false",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true"
})
@AutoConfigureMockMvc
class CartPostgresIntegrationTest {

    private static final String CUSTOMER_A_EMAIL = "cart-owner@example.com";
    private static final String CUSTOMER_B_EMAIL = "other-customer@example.com";

    @Container
    private static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:17")
                    .withDatabaseName("jcommerce_test")
                    .withUsername("jcommerce")
                    .withPassword("jcommerce");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @BeforeEach
    void cleanDatabase() {
        cartItemRepository.deleteAll();
        cartRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void appliesAllMigrationsAndCreatesCartSchemaInPostgres() {
        flyway.validate();

        assertEquals("10", flyway.info().current().getVersion().getVersion());
        assertEquals(2, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE table_schema = 'public' AND table_name IN ('cart', 'cart_item')",
                Integer.class
        ));
        assertTrue(jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM information_schema.table_constraints "
                        + "WHERE table_schema = 'public' AND table_name = 'cart_item' "
                        + "AND constraint_name = 'uk_cart_items_cart_product')",
                Boolean.class
        ));
    }

    @Test
    void requiresAuthenticationToAccessCart() throws Exception {
        mockMvc.perform(get("/cart"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCanAddAndReadOwnCartItem() throws Exception {
        createUser(CUSTOMER_A_EMAIL);
        Product product = createProduct();
        String token = bearerToken(CUSTOMER_A_EMAIL);

        mockMvc.perform(post("/cart")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemRequest(product.getId(), 2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(product.getId().toString()))
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        mockMvc.perform(get("/cart")
                        .header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.total").value(25.0));
    }

    @Test
    void customerCannotUpdateOrRemoveAnotherCustomersCartItem() throws Exception {
        createUser(CUSTOMER_A_EMAIL);
        createUser(CUSTOMER_B_EMAIL);
        Product product = createProduct();
        String customerAToken = bearerToken(CUSTOMER_A_EMAIL);
        String customerBToken = bearerToken(CUSTOMER_B_EMAIL);

        String addResponse = mockMvc.perform(post("/cart")
                        .header(HttpHeaders.AUTHORIZATION, customerAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemRequest(product.getId(), 2)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        UUID itemId = UUID.fromString(
                objectMapper.readTree(addResponse).path("items").get(0).path("id").asString());

        mockMvc.perform(put("/cart/items/{itemId}", itemId)
                        .header(HttpHeaders.AUTHORIZATION, customerBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":7}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/cart/items/{itemId}", itemId)
                        .header(HttpHeaders.AUTHORIZATION, customerBToken))
                .andExpect(status().isNotFound());

        CartItem persistedItem = cartItemRepository.findById(itemId).orElseThrow();
        assertEquals(2, persistedItem.getQuantity());

        mockMvc.perform(get("/cart")
                        .header(HttpHeaders.AUTHORIZATION, customerBToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void rejectsInvalidQuantityAtHttpBoundary() throws Exception {
        createUser(CUSTOMER_A_EMAIL);
        Product product = createProduct();
        String token = bearerToken(CUSTOMER_A_EMAIL);

        mockMvc.perform(post("/cart")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addItemRequest(product.getId(), 0)))
                .andExpect(status().isBadRequest());

        assertTrue(cartRepository.findByUser_Id(userRepository.findByEmail(CUSTOMER_A_EMAIL)
                .orElseThrow()
                .getId()).isEmpty());
    }

    @Test
    void loginTokenUsesUserIdAsSubjectWithoutEmailClaim() {
        User user = createUser(CUSTOMER_A_EMAIL);

        String token = bearerToken(CUSTOMER_A_EMAIL).substring("Bearer ".length());
        var jwt = jwtDecoder.decode(token);

        assertEquals(user.getId().toString(), jwt.getSubject());
        assertFalse(jwt.getClaims().containsKey("email"));
    }

    private User createUser(String email) {
        var user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("test-password"));
        user.setRole(Role.CUSTOMER);
        user.setActive(true);
        return userRepository.saveAndFlush(user);
    }

    private Product createProduct() {
        var category = new Category();
        category.setName("Test category");
        category.setSlug("test-category");
        category.setActive(true);
        category = categoryRepository.saveAndFlush(category);

        var product = new Product();
        product.setName("Test product");
        product.setSlug("test-product");
        product.setDescription("Product for cart integration test");
        product.setPrice(new BigDecimal("12.50"));
        product.setQuantity(10);
        product.setActive(true);
        product.setCategory(category);
        return productRepository.saveAndFlush(product);
    }

    private String bearerToken(String email) {
        return "Bearer " + authService.login(new LoginRequest(email, "test-password"));
    }

    private String addItemRequest(UUID productId, int quantity) {
        return "{\"productId\":\"" + productId + "\",\"quantity\":" + quantity + "}";
    }
}
