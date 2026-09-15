package com.modpulse.modpulse.service;

import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.exception.ModNotFoundException;
import com.modpulse.modpulse.repositories.ModRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;

@Service
@RequiredArgsConstructor
public class ModService {
    private final ModRepository modRepository;
    private final MongoTemplate mongoTemplate;

    public UniversalMod getUniversalModById(String id){
        return modRepository.findById(id).orElseThrow(() -> new ModNotFoundException(id));
    }
    public List<UniversalMod> getAllMods(){
        return modRepository.findAll();
    }
    public List<UniversalMod> getUniversalModByTitle(String title){
        return modRepository.findByName(title);
    }

    public List<UniversalMod> searchMods(String query, String source, int page, int size){
        RequestValidation.validate(query, page, size);
        if (source != null && source.length() > 100) {
            throw new IllegalArgumentException("source must be at most 100 characters");
        }
        Query mongoQuery = new Query();

        if(query != null && !query.isBlank()){
            mongoQuery.addCriteria(Criteria.where("name").regex(Pattern.quote(query.trim()),"i"));
        }

        if(source != null && !source.isBlank()){
            mongoQuery.addCriteria(Criteria.where("sourceApi").is(source.trim()));

        }
        mongoQuery.with(PageRequest.of(page, size, Sort.by("id")));
        return mongoTemplate.find(mongoQuery, UniversalMod.class);

    }

}
