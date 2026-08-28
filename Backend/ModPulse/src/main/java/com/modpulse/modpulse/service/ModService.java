package com.modpulse.modpulse.service;

import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.repositories.ModRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModService {
    private final ModRepository modRepository;
    private final MongoTemplate mongoTemplate;

    public UniversalMod getUniversalModById(String id){
        return modRepository.findById(id).orElseThrow(() -> new RuntimeException("Mod not found"));
    }
    public List<UniversalMod> getAllMods(){
        return modRepository.findAll();
    }
    public List<UniversalMod> getUniversalModByTitle(String title){
        return modRepository.findByName(title);
    }

    public List<UniversalMod> searchMods(String query, String game, String source, int page, int size){
        Query mongoQuery = new Query();

        if(query != null){
            mongoQuery.addCriteria(Criteria.where("name").regex(query,"i"));
        }

        if(game != null){
            mongoQuery.addCriteria(Criteria.where("game").is(game));

        }

        if(source != null){
            mongoQuery.addCriteria(Criteria.where("source").is(source));

        }
        mongoQuery.with(PageRequest.of(page, size));
        return mongoTemplate.find(mongoQuery, UniversalMod.class);

    }

}
