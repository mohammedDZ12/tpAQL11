package tp3.ex3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests d'intégration - Exercice 3
 * Intégration d'API avec Mocking : ProductService -> ProductApiClient
 *
 * Scénarios testés :
 * 1. Récupération réussie d'un produit
 * 2. Format de données incompatible (DataFormatException)
 * 3. Échec d'appel d'API (ApiException)
 * 4. Vérification que l'API est appelée avec le bon argument
 * 5. ID de produit invalide (null ou vide)
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductApiClient productApiClient;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productApiClient);
    }

    // ---------------------------------------------------------------
    // Scénario 1 : Récupération réussie
    // ---------------------------------------------------------------

    @Test
    @DisplayName("getProduct doit appeler l'API avec le bon productId")
    void testGetProduct_CallsApiWithCorrectId() {
        // Arrange
        String productId = "PROD-001";
        Product expected = new Product(productId, "Laptop Pro", 1299.99, "Electronics");
        when(productApiClient.getProduct(productId)).thenReturn(expected);

        // Act
        productService.getProduct(productId);

        // Assert
        verify(productApiClient, times(1)).getProduct(productId);
    }

    @Test
    @DisplayName("getProduct doit retourner le produit renvoyé par l'API")
    void testGetProduct_ReturnsProductFromApi() {
        // Arrange
        String productId = "PROD-002";
        Product expected = new Product(productId, "Wireless Mouse", 39.99, "Accessories");
        when(productApiClient.getProduct(productId)).thenReturn(expected);

        // Act
        Product result = productService.getProduct(productId);

        // Assert
        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("Wireless Mouse", result.getName());
        assertEquals(39.99, result.getPrice());
        assertEquals("Accessories", result.getCategory());
    }

    // ---------------------------------------------------------------
    // Scénario 2 : Format de données incompatible
    // ---------------------------------------------------------------

    @Test
    @DisplayName("getProduct doit propager DataFormatException si le format est incompatible")
    void testGetProduct_DataFormatException_IsPropagated() {
        // Arrange
        String productId = "PROD-BAD-FORMAT";
        when(productApiClient.getProduct(productId))
                .thenThrow(new DataFormatException("Incompatible data format from API"));

        // Act & Assert
        DataFormatException ex = assertThrows(DataFormatException.class,
                () -> productService.getProduct(productId));

        assertEquals("Incompatible data format from API", ex.getMessage());
        verify(productApiClient, times(1)).getProduct(productId);
    }

    // ---------------------------------------------------------------
    // Scénario 3 : Échec d'appel d'API
    // ---------------------------------------------------------------

    @Test
    @DisplayName("getProduct doit propager ApiException en cas d'échec d'API")
    void testGetProduct_ApiException_IsPropagated() {
        // Arrange
        String productId = "PROD-UNAVAILABLE";
        when(productApiClient.getProduct(productId))
                .thenThrow(new ApiException("API server unreachable"));

        // Act & Assert
        ApiException ex = assertThrows(ApiException.class,
                () -> productService.getProduct(productId));

        assertEquals("API server unreachable", ex.getMessage());
        verify(productApiClient, times(1)).getProduct(productId);
    }

    @Test
    @DisplayName("getProduct doit propager ApiException avec timeout")
    void testGetProduct_ApiTimeout_ThrowsApiException() {
        // Arrange
        String productId = "PROD-TIMEOUT";
        when(productApiClient.getProduct(productId))
                .thenThrow(new ApiException("Request timed out", new RuntimeException("timeout")));

        // Act & Assert
        assertThrows(ApiException.class, () -> productService.getProduct(productId));
    }

    // ---------------------------------------------------------------
    // Scénario 4 : ID invalide (validation côté service)
    // ---------------------------------------------------------------

    @Test
    @DisplayName("getProduct doit lever IllegalArgumentException si l'ID est null")
    void testGetProduct_NullId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productService.getProduct(null));

        // L'API ne doit pas être appelée
        verify(productApiClient, never()).getProduct(any());
    }

    @Test
    @DisplayName("getProduct doit lever IllegalArgumentException si l'ID est vide")
    void testGetProduct_EmptyId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productService.getProduct(""));

        verify(productApiClient, never()).getProduct(any());
    }

    // ---------------------------------------------------------------
    // Scénario 5 : Vérification que l'API n'est appelée qu'une fois
    // ---------------------------------------------------------------

    @Test
    @DisplayName("getProduct ne doit appeler l'API qu'une seule fois")
    void testGetProduct_ApiCalledExactlyOnce() {
        // Arrange
        String productId = "PROD-003";
        when(productApiClient.getProduct(productId))
                .thenReturn(new Product(productId, "Keyboard", 79.99, "Accessories"));

        // Act
        productService.getProduct(productId);

        // Assert
        verify(productApiClient, times(1)).getProduct(productId);
        verify(productApiClient, never()).getProduct("OTHER-ID");
    }
}
