package com.modpulse.modpulse.controllers;


import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.service.ModService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/mods")
@RequiredArgsConstructor
public class ModController {
    private final ModService modService;
    @GetMapping("/{id}")
    public ResponseEntity<UniversalMod> getModById(@PathVariable String id){
        UniversalMod universalMod = modService.getUniversalModById(id);
        return ResponseEntity.ok(universalMod);
    }

    /**
     * returns a list of universal mods that a user will query the data base with
     * @param title to serach by
     * @return results
     */
    public ResponseEntity<List<UniversalMod>> getModsByTitle(@PathVariable String title){
        List<UniversalMod> universalModList = modService.getUniversalModByTitle(title);
        return ResponseEntity.ok(universalModList);
    }

    @GetMapping
    public ResponseEntity<List<UniversalMod>> getAllMods() {
        List<UniversalMod> universalModsList = modService.getAllMods();
        return ResponseEntity.ok(universalModsList);
    }



}
