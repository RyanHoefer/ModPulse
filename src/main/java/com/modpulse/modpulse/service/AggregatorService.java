package com.modpulse.modpulse.service;

import com.modpulse.modpulse.Mappers.ModrinthMapper;
import com.modpulse.modpulse.client.modrinth.ModrinthApiClient;
import com.modpulse.modpulse.client.response.ModrinthSearchResponse;
import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.repositories.ModRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class AggregatorService {

    private final ModrinthMapper modrinthMapper;
    private final ScoringService scoringService;
    private final ModrinthApiClient modrinthApiClient;
    private final ModRepository modRepository;

    public List<UniversalMod> syncFromModrinth(String query, int page, int size){
        int offset = page * size;

        ModrinthSearchResponse response = modrinthApiClient.searchMods(query, size, offset);

        if(response == null || response.getHits() == null){
            return Collections.emptyList();
        }

        List<UniversalMod> mods = response.getHits().stream().map(modrinthMapper::toUniversalMod).toList();

        mods.forEach(mod -> mod.setScore((int) scoringService.calculate(mod)));

        List<UniversalMod> toSave = mods.stream().map(this::upsertMod).toList();

        return toSave;
    }

    public UniversalMod upsertMod(UniversalMod mod){
        Optional<UniversalMod> existing = modRepository.findByIdAndSourceApi(mod.getExternalId(), mod.getSourceApi());

        if(existing.isPresent()){
            UniversalMod existingMod = existing.get();
            existingMod.setDownloads(mod.getDownloads());
            existingMod.setFollows(mod.getFollows());
            existingMod.setScore(mod.getScore());
            existingMod.setDate_modified(mod.getDate_modified());
            return modRepository.save(existingMod);
        }
        return modRepository.save(mod);
    }







}
