import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserDaoIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");

    private static SessionFactory sessionFactory;
    private UserDao userDao;

    @BeforeAll
    static void setUpClass() {
        Configuration cfg = new Configuration();
        cfg.setProperty("hibernate.connection.driver_class", postgres.getDriverClassName());
        cfg.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        cfg.setProperty("hibernate.connection.username", postgres.getUsername());
        cfg.setProperty("hibernate.connection.password", postgres.getPassword());
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        cfg.setProperty("hibernate.show_sql", "false");
        cfg.addAnnotatedClass(User.class);

        sessionFactory = cfg.buildSessionFactory();
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDao(sessionFactory);
        cleanDatabase();
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    @AfterAll
    static void tearDownClass() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    private void cleanDatabase() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.createQuery("delete from User").executeUpdate();
            session.getTransaction().commit();
        } catch (Exception e) {

        }
    }

    @Test
    void save_And_FindById_Success() {
        User user = new User("Анна", "anna@test.com", 28);

        User savedUser = userDao.save(user);
        assertNotNull(savedUser.getId());

        User foundUser = userDao.findById(savedUser.getId());
        assertNotNull(foundUser);
        assertEquals("anna@test.com", foundUser.getEmail());
    }

    @Test
    void findAll_Success() {
        userDao.save(new User("User1", "u1@test.com", 20));
        userDao.save(new User("User2", "u2@test.com", 22));

        List<User> users = userDao.findAll();
        assertEquals(2, users.size());
    }

    @Test
    void update_Success() {
        User user = new User("Старое имя", "old@test.com", 25);
        User saved = userDao.save(user);

        saved.setName("Новое имя");
        saved.setEmail("new@test.com");
        saved.setAge(30);

        User updated = userDao.update(saved);
        assertEquals("Новое имя", updated.getName());
        assertEquals(30, updated.getAge());
    }

    @Test
    void delete_Success() {
        User user = new User("Удаляемый", "del@test.com", 40);
        User saved = userDao.save(user);

        assertTrue(userDao.delete(saved.getId()));
        assertNull(userDao.findById(saved.getId()));
    }

    @Test
    void delete_NotFound_ReturnsFalse() {
        assertFalse(userDao.delete(999L));
    }
}
