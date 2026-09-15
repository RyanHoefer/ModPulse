package com.modpulse.modpulse.controllers;

import com.modpulse.modpulse.models.UniversalMod;
import com.modpulse.modpulse.service.AggregatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.beans.factory.annotation.Value;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import java.util.List;

@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
public class syncController {

    private final AggregatorService aggregatorService;
    @Value("${app.sync-token:}")
    private String syncToken;

    @PostMapping("/modrinth")
    public ResponseEntity<List<UniversalMod>> syncModrinth(@RequestHeader(value = "Authorization", required = false) String authorization,
                                                           @RequestParam(defaultValue = "") String query,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size){
        if (syncToken == null || syncToken.isBlank() || authorization == null
                || !MessageDigest.isEqual(("Bearer " + syncToken).getBytes(StandardCharsets.UTF_8), authorization.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(401).build();
        }
        List<UniversalMod> mods = aggregatorService.syncFromModrinth(query,page,size);
        return ResponseEntity.ok(mods);
    }

}
