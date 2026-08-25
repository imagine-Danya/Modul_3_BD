import java.util.ArrayList;
import java.util.List;

public class UserService {
    private UserDao userDao;

    public UserService() {
        this.userDao = new UserDao();
    }

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public UserResponseDTO createUser(UserCreateRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (request.getEmail() == null || !request.getEmail().contains("@")) {
            throw new IllegalArgumentException("Некорректный email: " + request.getEmail());
        }
        if (request.getAge() < 0 || request.getAge() > 150) {
            throw new IllegalArgumentException("Некорректный возраст: " + request.getAge());
        }

        User user = UserMapper.toEntity(request);
        User saved = userDao.save(user);
        return UserMapper.toDTO(saved);
    }

    public UserResponseDTO getUserById(Long id) {
        User user = userDao.findById(id);
        if (user == null) return null;
        return UserMapper.toDTO(user);
    }

    public List<UserResponseDTO> getAllUsers() {
        List<User> users = userDao.findAll();
        List<UserResponseDTO> result = new ArrayList<>();
        for (User user : users) {
            result.add(UserMapper.toDTO(user));
        }
        return result;
    }

    public UserResponseDTO updateUser(Long id, UserUpdateRequest request) {
        User user = userDao.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("Пользователь с id=" + id + " не найден");
        }

        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (request.getEmail() == null || !request.getEmail().contains("@")) {
            throw new IllegalArgumentException("Некорректный email: " + request.getEmail());
        }
        if (request.getAge() < 0 || request.getAge() > 150) {
            throw new IllegalArgumentException("Некорректный возраст: " + request.getAge());
        }

        UserMapper.updateEntity(user, request);
        User updated = userDao.update(user);
        return UserMapper.toDTO(updated);
    }

    public boolean deleteUser(Long id) {
        return userDao.delete(id);
    }
}
