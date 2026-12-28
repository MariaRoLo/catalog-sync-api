package com.mfrodriguez.catalogsync.vtex;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Talks to a VTEX store's public Catalog API (catalog_system/pub) — no API key needed,
 * it's the same endpoint the store's own search page calls.
 */
@Component
public class VtexClient {

    // The account becomes part of the host, so anything like "evil.com/" would send the request elsewhere (SSRF)
    private static final Pattern ACCOUNT = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9-]{0,62}");

    private final RestClient restClient;

    public VtexClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public List<VtexProduct> searchProducts(String account, String query) {
        if (!ACCOUNT.matcher(account).matches()) {
            throw new InvalidAccountException();
        }
        String url = "https://" + account + ".vtexcommercestable.com.br/api/catalog_system/pub/products/search?ft={query}";

        VtexProduct[] response = restClient.get().uri(url, query).retrieve().body(VtexProduct[].class);
        return response == null ? List.of() : List.of(response);
    }
}
