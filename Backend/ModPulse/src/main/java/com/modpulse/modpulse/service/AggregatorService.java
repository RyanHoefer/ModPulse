package com.modpulse.modpulse.service;

import com.modpulse.modpulse.Mappers.ModrinthMapper;
import com.modpulse.modpulse.client.modrinth.ModrinthApiClient;
import com.modpulse.modpulse.client.response.ModrinthSearchResponse;
import com.modpulse.modpulse.models.UniversalMod;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AggregatorService {
    private final ModrinthMapper modrinthMapper;
    private final ScoringService scoringService;
    private final ModrinthApiClient modrinthApiClient;
    private final MongoTemplate mongoTemplate;

    public List<UniversalMod> syncFromModrinth(String query, int page, int size) {
        RequestValidation.validate(query, page, size);
        ModrinthSearchResponse response = modrinthApiClient.searchMods(query == null ? "" : query.trim(), size, page * size);
        if (response == null || response.getHits() == null) return Collections.emptyList();
        return response.getHits().stream().map(modrinthMapper::toUniversalMod).map(mod -> {
            mod.setScore((int) scoringService.calculate(mod));
            return upsertMod(mod);
        }).toList();
    }

    public UniversalMod upsertMod(UniversalMod mod) {
        if (mod.getExternalId() == null || mod.getExternalId().isBlank()
                || mod.getSourceApi() == null || mod.getSourceApi().isBlank()) {
            throw new IllegalArgumentException("A source and external ID are required");
        }
        Query query = Query.query(Criteria.where("externalId").is(mod.getExternalId()).and("sourceApi").is(mod.getSourceApi()));
        Document document = new Document();
        mongoTemplate.getConverter().write(mod, document);
        document.remove("_id");
        Update update = new Update();
        document.forEach(update::set);
        // Include nulls so removed upstream metadata does not survive a refresh.
        for (String field : List.of("description", "iconUrl", "slug", "date_modified", "author", "date_created",
                "categories", "project_type", "license", "client_side", "server_side")) {
            if (!document.containsKey(field)) update.unset(field);
        }
        try {
            return mongoTemplate.findAndModify(query, update,
                    FindAndModifyOptions.options().upsert(true).returnNew(true), UniversalMod.class);
        } catch (DuplicateKeyException concurrentInsert) {
            return mongoTemplate.findAndModify(query, update,
                    FindAndModifyOptions.options().returnNew(true), UniversalMod.class);
        }
    }
}
