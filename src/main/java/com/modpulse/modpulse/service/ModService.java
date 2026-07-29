package com.modpulse.modpulse.service;

import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.repositories.ModRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModService {
    private final ModRepository modRepository;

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
        return modRepository.findByGame();
    }

}
