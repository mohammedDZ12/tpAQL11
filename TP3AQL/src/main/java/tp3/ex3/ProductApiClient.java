package tp3.ex3;

public interface ProductApiClient {
    /**
     * Fetches a product from the external API by its ID.
     *
     * @param productId the product identifier
     * @return the Product object
     * @throws ApiException if the API call fails
     * @throws DataFormatException if the response format is incompatible
     */
    Product getProduct(String productId) throws ApiException, DataFormatException;
}
