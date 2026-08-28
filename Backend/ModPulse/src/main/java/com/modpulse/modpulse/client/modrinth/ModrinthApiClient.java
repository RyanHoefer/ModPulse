package com.modpulse.modpulse.client.modrinth;

import com.modpulse.modpulse.client.response.ModrinthMod;
import com.modpulse.modpulse.client.response.ModrinthSearchResponse;
import com.modpulse.modpulse.config.RestTemplateConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class ModrinthApiClient {

    private final RestTemplate restTemplate;

    private static final String MODRINTH_BASE_URL = "https:api.modrinth.com/v2";

    public ModrinthSearchResponse searchMods(String query, int limit, int offset){
        String url = MODRINTH_BASE_URL + "/search?query=" + query + "&limit=" + limit + "&offset" + offset;
        return restTemplate.getForObject(url, ModrinthSearchResponse.class);
    }

    public ModrinthMod getModById(String id){
        String url = MODRINTH_BASE_URL + "/project/" + id;
        return restTemplate.getForObject(url, ModrinthMod.class);
    }


}
