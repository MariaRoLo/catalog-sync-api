package com.mfrodriguez.catalogsync.vtex;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class VtexClientTest {

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final VtexClient client = new VtexClient(builder);

    @ParameterizedTest
    @ValueSource(strings = {
            "evil.com/", "evil.com/x?", "evil.com#", "user@evil.com/", "localhost:8080/", "169.254.169.254/",
            "a.b", "store\n", "{store}", "-store", " ", ""})
    void rejectsAccountsThatCouldChangeTheHost(String account) {
        assertThrows(InvalidAccountException.class, () -> client.searchProducts(account, "shoes"));
        server.verify(); // no request was sent
    }

    @Test
    void callsTheStoreAndEncodesTheQueryOnce() {
        server.expect(requestTo("https://my-store1.vtexcommercestable.com.br"
                        + "/api/catalog_system/pub/products/search?ft=jard%C3%ADn%20%26%20sol"))
                .andRespond(withSuccess("[{\"productId\": \"1\", \"productName\": \"Silla\"}]", MediaType.APPLICATION_JSON));

        assertEquals("1", client.searchProducts("my-store1", "jardín & sol").get(0).productId());
        server.verify();
    }
}
