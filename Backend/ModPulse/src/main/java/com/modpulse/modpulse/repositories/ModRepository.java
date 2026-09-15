package com.modpulse.modpulse.repositories;

import com.modpulse.modpulse.models.UniversalMod;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ModRepository extends MongoRepository<UniversalMod, String> {
    List<UniversalMod> findByName(String name);
}
