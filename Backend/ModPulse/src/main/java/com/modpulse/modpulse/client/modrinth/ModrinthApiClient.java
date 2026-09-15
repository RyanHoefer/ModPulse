package com.modpulse.modpulse.client.modrinth;

import com.modpulse.modpulse.client.response.ModrinthSearchResponse;
import com.modpulse.modpulse.client.response.ModrinthMod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class ModrinthApiClient {
    private final RestTemplate restTemplate;
    private static final String MODRINTH_BASE_URL = "https://api.modrinth.com/v2";

    public ModrinthSearchResponse searchMods(String query, int limit, int offset) {
        URI uri = UriComponentsBuilder.fromUriString(MODRINTH_BASE_URL + "/search")
                .queryParam("query", "{query}").queryParam("limit", limit).queryParam("offset", offset)
                .encode().buildAndExpand(query).toUri();
        return restTemplate.getForObject(uri, ModrinthSearchResponse.class);
    }

    public ModrinthMod getModById(String id) {
        URI uri = UriComponentsBuilder.fromUriString(MODRINTH_BASE_URL)
                .pathSegment("project", "{id}").encode().buildAndExpand(id).toUri();
        return restTemplate.getForObject(uri, ModrinthMod.class);
    }
}
