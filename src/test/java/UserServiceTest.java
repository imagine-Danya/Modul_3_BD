import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserService userService;

    private UserCreateRequest validCreateRequest;
    private UserUpdateRequest validUpdateRequest;
    private User mockUser;

    @BeforeEach
    void setUp() {
        validCreateRequest = new UserCreateRequest("Иван Иванов", "ivan@test.com", 25);
        validUpdateRequest = new UserUpdateRequest("Пётр Петров", "petr@test.com", 30);

        mockUser = new User("Иван Иванов", "ivan@test.com", 25);
        try {
            Field field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(mockUser, 1L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void createUser_Success() {
        when(userDao.save(any(User.class))).thenReturn(mockUser);

        UserResponseDTO result = userService.createUser(validCreateRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ivan@test.com", result.getEmail());
        verify(userDao, times(1)).save(any(User.class));
    }

    @Test
    void createUser_InvalidEmail_ThrowsException() {
        UserCreateRequest badRequest = new UserCreateRequest("Иван", "bad-email", 25);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                userService.createUser(badRequest));

        assertTrue(exception.getMessage().contains("Некорректный email"));
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void updateUser_UserNotFound_ThrowsException() {
        when(userDao.findById(99L)).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                userService.updateUser(99L, validUpdateRequest));

        assertTrue(exception.getMessage().contains("не найден"));
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void deleteUser_Success() {
        when(userDao.delete(1L)).thenReturn(true);
        assertTrue(userService.deleteUser(1L));
        verify(userDao, times(1)).delete(1L);
    }
}
