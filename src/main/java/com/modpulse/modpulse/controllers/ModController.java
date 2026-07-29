package com.modpulse.modpulse.controllers;


import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.service.ModService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    @GetMapping("/{title}")
    public ResponseEntity<List<UniversalMod>> getModsByTitle(@PathVariable String title){
        List<UniversalMod> universalModList = modService.getUniversalModByTitle(title);
        return ResponseEntity.ok(universalModList);
    }

    @GetMapping
    public ResponseEntity<List<UniversalMod>> searchMods(@RequestParam(required = false) String query,
    @RequestParam(required = false) String game,
                                                         @RequestParam(required = false) String source,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size) {



        List<UniversalMod> universalModsList = modService.searchMods(query, game, source, page, size);
        return ResponseEntity.ok(universalModsList);
    }



}
