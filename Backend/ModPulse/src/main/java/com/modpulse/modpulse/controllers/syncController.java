package com.modpulse.modpulse.controllers;

import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.service.AggregatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
public class syncController {

    private final AggregatorService aggregatorService;

    @PostMapping("/modrinth")
    public ResponseEntity<List<UniversalMod>> syncModrinth(@RequestParam(defaultValue = "") String query,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size){
        List<UniversalMod> mods = aggregatorService.syncFromModrinth(query,page,size);
        return ResponseEntity.ok(mods);
    }

}
