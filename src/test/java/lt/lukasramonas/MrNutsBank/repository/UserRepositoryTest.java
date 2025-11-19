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

import java.util.List;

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
    public void postgres_ConnectionEstablished(){
        assertTrue(postgres.isCreated());
        assertTrue(postgres.isRunning());
    }

    @Test
    public void save_ShouldReturn_SavedUser(){
        User user = new User("John Pork", "porker11", "porkpass22$", "john.pork@gmail.com");

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals(user.getName(), savedUser.getName());
        assertEquals(user.getUsername(),savedUser.getUsername());
        assertEquals(user.getPassword(),savedUser.getPassword());
        assertEquals(user.getEmail(),savedUser.getEmail());
    }

    @Test
    public void findAll_ShouldReturnAllSavedUsers(){
        User user1 = new User("John Pork", "porker11", "porkpass22$", "john.pork@gmail.com");
        User user2 = new User("Marvin Moose", "marvin912", "marvinpass4", "marvin.moose@gmail.com");
        User user3 = new User("Crispin Crow", "crispy4", "crispCrow991", "crispy.crow@gmail.com");

        userRepository.saveAll(List.of(user1,user2,user3));
        List<String> savedUsernames = userRepository.findAll()
        .stream()
        .map(User::getUsername)
        .toList();

        assertEquals(3,userRepository.findAll().size());
        assertTrue(
                savedUsernames.containsAll(
                        List.of(
                                user1.getUsername(),
                                user2.getUsername(),
                                user3.getUsername())));

    }

    @Test
    public void findByUsername_ShouldReturnUser(){
        User user = new User("John Pork", "porker11", "porkpass22$", "john.pork@gmail.com");

        userRepository.save(user);

        User savedUser = userRepository.findByUsername(user.getUsername()).orElseGet(() -> null);

        assertNotNull(savedUser);
        assertEquals(user.getName(), savedUser.getName());
        assertEquals(user.getUsername(),savedUser.getUsername());
        assertEquals(user.getPassword(),savedUser.getPassword());
        assertEquals(user.getEmail(),savedUser.getEmail());
    }

    @Test
    public void findByEmail_ShouldReturnUser(){
        User user = new User("John Pork", "porker11", "porkpass22$", "john.pork@gmail.com");

        userRepository.save(user);

        User savedUser = userRepository.findByEmail(user.getEmail()).orElseGet(() -> null);

        assertNotNull(savedUser);
        assertEquals(user.getName(), savedUser.getName());
        assertEquals(user.getUsername(),savedUser.getUsername());
        assertEquals(user.getPassword(),savedUser.getPassword());
        assertEquals(user.getEmail(),savedUser.getEmail());
    }

    @Test
    public void save_NullNameShouldThrow_DataIntegrityViolationException(){
        User user = new User();
        user.setUsername("porker11");
        user.setPassword("porkpass22$");
        user.setEmail("john.pork@gmail.com");

        assertThrows(DataIntegrityViolationException.class,() -> {
            userRepository.save(user);
        });
    }

    @Test
    public void save_NullUsernameShouldThrow_DataIntegrityViolationException(){
        User user = new User();
        user.setName("John Pork");
        user.setPassword("porkpass22$");
        user.setEmail("john.pork@gmail.com");

        assertThrows(DataIntegrityViolationException.class,() -> {
            userRepository.save(user);
        });
    }

    @Test
    public void save_NullPasswordShouldThrow_DataIntegrityViolationException(){
        User user = new User();
        user.setName("John Pork");
        user.setUsername("porker11");
        user.setEmail("john.pork@gmail.com");

        assertThrows(DataIntegrityViolationException.class,() -> {
            userRepository.save(user);
        });
    }

    @Test
    public void save_NullEmailShouldThrow_DataIntegrityViolationException(){
        User user = new User();
        user.setName("John Pork");
        user.setUsername("porker11");
        user.setPassword("porkpass22$");

        assertThrows(DataIntegrityViolationException.class,() -> {
            userRepository.save(user);
        });
    }

    @Test
    public void save_NonUniqueUsernameShouldThrow_DataIntegrityViolationException(){
        User user1 = new User("Bob", "bobbyUsername", "bobbyPass", "bob@gmail.com");
        User user2 = new User("Fred", "bobbyUsername", "fredPass", "fred@gmail.com");

        userRepository.save(user1);

        assertThrows(DataIntegrityViolationException.class,() -> {
            userRepository.save(user2);
        });
    }

    @Test
    public void save_NonUniqueEmailShouldThrow_DataIntegrityViolationException(){
        User user1 = new User("Bob", "bobbyUsername", "bobbyPass", "bob@gmail.com");
        User user2 = new User("Louis", "louisUsername", "fredPass", "bob@gmail.com");

        userRepository.save(user1);

        assertThrows(DataIntegrityViolationException.class,() -> {
            userRepository.save(user2);
        });
    }
}