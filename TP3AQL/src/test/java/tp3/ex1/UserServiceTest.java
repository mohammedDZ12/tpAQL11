package tp3.ex1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests d'intégration - Exercice 1
 * Interaction simple entre UserService et UserRepository
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository);
    }

    @Test
    @DisplayName("getUserById doit appeler findUserById avec le bon ID")
    void testGetUserById_CallsRepositoryWithCorrectId() {
        // Arrange
        long userId = 1L;
        User expectedUser = new User(userId, "Alice", "alice@example.com");
        when(userRepository.findUserById(userId)).thenReturn(expectedUser);

        // Act
        User result = userService.getUserById(userId);

        // Assert
        verify(userRepository, times(1)).findUserById(userId);
        assertEquals(expectedUser, result);
    }

    @Test
    @DisplayName("getUserById doit retourner l'utilisateur correct")
    void testGetUserById_ReturnsCorrectUser() {
        // Arrange
        long userId = 42L;
        User expectedUser = new User(userId, "Bob", "bob@example.com");
        when(userRepository.findUserById(userId)).thenReturn(expectedUser);

        // Act
        User result = userService.getUserById(userId);

        // Assert
        assertNotNull(result);
        assertEquals(42L, result.getId());
        assertEquals("Bob", result.getName());
        assertEquals("bob@example.com", result.getEmail());
    }

    @Test
    @DisplayName("getUserById doit retourner null si l'utilisateur n'existe pas")
    void testGetUserById_ReturnsNullWhenUserNotFound() {
        // Arrange
        long userId = 999L;
        when(userRepository.findUserById(userId)).thenReturn(null);

        // Act
        User result = userService.getUserById(userId);

        // Assert
        assertNull(result);
        verify(userRepository, times(1)).findUserById(userId);
    }

    @Test
    @DisplayName("getUserById ne doit appeler le repository qu'une seule fois")
    void testGetUserById_CallsRepositoryExactlyOnce() {
        // Arrange
        long userId = 10L;
        when(userRepository.findUserById(userId)).thenReturn(new User(userId, "Charlie", "charlie@example.com"));

        // Act
        userService.getUserById(userId);

        // Assert
        verify(userRepository, times(1)).findUserById(userId);
        verify(userRepository, never()).findUserById(99L);
    }
}
