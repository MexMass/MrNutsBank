package lt.lukasramonas.MrNutsBank.repository;

import lt.lukasramonas.MrNutsBank.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18.1");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    UserRepository userRepository;

    @Test
    public void postgresTestContainer_ConnectionEstablished(){
        assertTrue(postgres.isCreated());
        assertTrue(postgres.isRunning());
    }

    @Test
    public void save_ShouldReturn_SavedUser(){
        User user = new User("John Pork", "porker11", "porkpass22$", "john.pork@gmail.com");

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("John Pork", savedUser.getName());
        assertEquals("porker11",savedUser.getUsername());
        assertEquals("porkpass22$",savedUser.getPassword());
        assertEquals("john.pork@gmail.com",savedUser.getEmail());
    }

    @Test
    public void save_NullValuesShouldThrow_DataIntegrityViolationException(){
        User user = new User();
        assertThrows(DataIntegrityViolationException.class,() -> {
            User savedUser = userRepository.save(user);
        });
    }

}