package com.modpulse.modpulse.service;

import com.modpulse.modpulse.models.UniversalMod;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;

@Service
public class ScoringService {

    private static final double RECENCY_HALF_LIFE_DAYS = 180.0;

    public double calculate(UniversalMod mod){
        double downloadScore = Math.log10(mod.getDownloads() + 1) * 40;
        double followScore =  Math.log10(mod.getFollows() + 1) * 50;
        double recencyScore = calculateRecency(mod.getDate_modified());
        return downloadScore + followScore + recencyScore;
    }

    /**
     * example of ISO 8601 format is 2026-08-01T00:31:45.637245+00:00
     * @param date_Modified in ISO 8601
     * @return score reperesenting recency 0 days is 100 score, 500 days is ~15 score
     */



    private double calculateRecency(OffsetDateTime date_Modified) {
        long daysSinceUpdate = ChronoUnit.DAYS.between(date_Modified, OffsetDateTime.now());
        double decayRate = Math.log(2) / RECENCY_HALF_LIFE_DAYS;
        return 100.0 * Math.exp(-decayRate * daysSinceUpdate);
    }

}
