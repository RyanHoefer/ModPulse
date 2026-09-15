package com.modpulse.modpulse;

import com.modpulse.modpulse.client.modrinth.ModrinthApiClient;
import com.modpulse.modpulse.config.RestTemplateConfig;
import com.modpulse.modpulse.controllers.ModController;
import com.modpulse.modpulse.controllers.syncController;
import com.modpulse.modpulse.exception.GlobalExceptionHandler;
import com.modpulse.modpulse.exception.ModNotFoundException;
import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.repositories.ModRepository;
import com.modpulse.modpulse.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DeploymentRegressionTests {
    @Test
    void modrinthRequestEncodesInputAndSendsPagingAndUserAgent() {
        RestTemplate rest = new RestTemplateConfig().restTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(rest).build();
        server.expect(requestTo("https://api.modrinth.com/v2/search?query=a%26b%20%2B%20c&limit=12&offset=24"))
                .andExpect(header("User-Agent", "RyanHoefer/ModPulse/0.0.1 (https://github.com/RyanHoefer/ModPulse)"))
                .andRespond(withSuccess("{\"hits\":[],\"offset\":24,\"limit\":12,\"total_hits\":0}", MediaType.APPLICATION_JSON));
        assertEquals(24, new ModrinthApiClient(rest).searchMods("a&b + c", 12, 24).getOffset());
        server.verify();
    }

    @Test
    void modrinthRateLimitIsReturnedWithRetryAfter() throws Exception {
        AggregatorService service = mock(AggregatorService.class);
        HttpHeaders headers = new HttpHeaders();
        headers.set("Retry-After", "17");
        when(service.syncFromModrinth("", 0, 20)).thenThrow(HttpClientErrorException.create(
                HttpStatus.TOO_MANY_REQUESTS, "Limited", headers, new byte[0], null));
        syncController controller = new syncController(service);
        ReflectionTestUtils.setField(controller, "syncToken", "test-admin-token");
        mvc(controller).perform(post("/api/sync/modrinth").header("Authorization", "Bearer test-admin-token"))
                .andExpect(status().isTooManyRequests()).andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header().string("Retry-After", "17"));
    }

    @Test
    void syncDeniesUnauthenticatedAndDisabledRequestsBeforeCallingService() throws Exception {
        AggregatorService service = mock(AggregatorService.class);
        syncController controller = new syncController(service);
        ReflectionTestUtils.setField(controller, "syncToken", "test-admin-token");
        MockMvc mvc = mvc(controller);
        mvc.perform(post("/api/sync/modrinth")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/sync/modrinth").header("Authorization", "Bearer wrong")).andExpect(status().isUnauthorized());
        ReflectionTestUtils.setField(controller, "syncToken", "");
        mvc.perform(post("/api/sync/modrinth").header("Authorization", "Bearer ")).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void idAndTitleRoutesAreDistinctAndMissingModsReturn404() throws Exception {
        ModService service = mock(ModService.class);
        UniversalMod mod = new UniversalMod();
        mod.setName("Sodium");
        when(service.getUniversalModById("123")).thenReturn(mod);
        when(service.getUniversalModByTitle("Sodium")).thenReturn(List.of(mod));
        when(service.getUniversalModById("missing")).thenThrow(new ModNotFoundException("missing"));
        MockMvc mvc = mvc(new ModController(service));
        mvc.perform(get("/api/mods/123")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Sodium"));
        mvc.perform(get("/api/mods/title/Sodium")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Sodium"));
        mvc.perform(get("/api/mods/missing")).andExpect(status().isNotFound());
        mvc.perform(get("/api/mods?page=oops")).andExpect(status().isBadRequest());
    }

    @Test
    void searchUsesLiteralTextAndStoredSourceFieldAndBoundsInput() {
        MongoTemplate mongo = mock(MongoTemplate.class);
        ModRepository repository = mock(ModRepository.class);
        ModService service = new ModService(repository, mongo);
        service.searchMods("  a.*  ", " modrinth ", 2, 12);
        var query = org.mockito.ArgumentCaptor.forClass(Query.class);
        verify(mongo).find(query.capture(), eq(UniversalMod.class));
        var namePattern = query.getValue().getQueryObject().get("name", java.util.regex.Pattern.class);
        assertTrue(namePattern.matcher("A.*").find());
        assertFalse(namePattern.matcher("abcdef").find());
        assertEquals("modrinth", query.getValue().getQueryObject().getString("sourceApi"));
        assertEquals(24, query.getValue().getSkip());
        assertEquals(12, query.getValue().getLimit());
        assertThrows(IllegalArgumentException.class, () -> service.searchMods("", null, -1, 12));
        assertThrows(IllegalArgumentException.class, () -> service.searchMods("", null, 0, 101));
        assertThrows(IllegalArgumentException.class, () -> service.searchMods("", null, Integer.MAX_VALUE, 12));
        assertThrows(IllegalArgumentException.class, () -> service.searchMods("x".repeat(201), null, 0, 12));
        when(repository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(ModNotFoundException.class, () -> service.getUniversalModById("missing"));
    }

    private MockMvc mvc(Object controller) {
        return MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
    }
}
