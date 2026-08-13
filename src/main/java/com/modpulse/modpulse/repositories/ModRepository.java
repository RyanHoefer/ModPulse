package com.modpulse.modpulse.repositories;

import com.modpulse.modpulse.models.UniversalMod;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Repository
public interface ModRepository extends MongoRepository<UniversalMod, String> {

    List<UniversalMod> findByName(String name);

    List<UniversalMod> findByNameAndGame(String name, String game);

    List<UniversalMod> findByGameOrderByScoreDesc(String game);

    List<UniversalMod> findByGameOrderByDownloaadsDesc(String game);

    Optional<UniversalMod> findByIdAndSourceApi(String externallId, String sourceApi);

    Page<UniversalMod> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<UniversalMod> findByNameContainingIgnoreCaseAndGameContainingIgnoreCaseAndSourceApi(String name, String game, String sourceApi);


}
