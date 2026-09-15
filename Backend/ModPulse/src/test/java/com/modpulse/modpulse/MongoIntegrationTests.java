package com.modpulse.modpulse;

import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.service.AggregatorService;
import com.modpulse.modpulse.service.ModService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Callable;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EnabledIfSystemProperty(named = "modpulse.integration", matches = "true")
class MongoIntegrationTests {
    private static final String DATABASE = "modpulse_regression_" + UUID.randomUUID().toString().replace("-", "");
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("MONGODB_URI", () -> "mongodb://127.0.0.1:27017/" + DATABASE);
    }
    @Autowired AggregatorService aggregator;
    @Autowired ModService service;
    @Autowired MongoTemplate mongo;

    @AfterAll
    static void cleanup(@Autowired MongoTemplate mongo) {
        assertEquals(DATABASE, mongo.getDb().getName());
        mongo.getDb().drop();
    }

    @Test
    void concurrentSyncIsUniqueAndRefreshesMetadataAndDates() throws Exception {
        UniversalMod mod = new UniversalMod();
        mod.setExternalId("test-external");
        mod.setSourceApi("modrinth");
        mod.setName("Old name");
        mod.setDescription("Old description");
        mod.setDate_modified(OffsetDateTime.parse("2026-09-14T12:00:00Z"));
        mod.setDate_created(OffsetDateTime.parse("2025-01-01T12:00:00Z"));
        try (var executor = Executors.newFixedThreadPool(4)) {
            List<Callable<UniversalMod>> calls = java.util.stream.IntStream.range(0, 8)
                    .mapToObj(i -> (Callable<UniversalMod>) () -> aggregator.upsertMod(mod)).toList();
            for (var result : executor.invokeAll(calls)) assertNotNull(result.get());
        }
        assertEquals(1, mongo.getCollection("mods").countDocuments());
        String id = service.searchMods(null, null, 0, 20).getFirst().getId();
        mod.setName("a.*");
        mod.setDescription(null);
        mod.setAuthor("New author");
        mod.setCategories(List.of("optimization"));
        mod.setDownloads(42);
        UniversalMod refreshed = aggregator.upsertMod(mod);
        assertEquals(id, refreshed.getId());
        assertNull(refreshed.getDescription());
        assertEquals("New author", refreshed.getAuthor());
        assertEquals(mod.getDate_modified().toInstant(), refreshed.getDate_modified().toInstant());
        assertEquals(List.of("optimization"), refreshed.getCategories());
        assertEquals(1, service.searchMods("a.*", "modrinth", 0, 20).size());
        assertTrue(service.searchMods("a.+", "modrinth", 0, 20).isEmpty());
        assertEquals(1, mongo.getCollection("mods").countDocuments());
        assertTrue(mongo.indexOps(UniversalMod.class).getIndexInfo().stream()
                .anyMatch(index -> index.getName().equals("external_source_unique") && index.isUnique()));
    }
}
