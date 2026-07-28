package com.modpulse.modpulse.Mappers;

import com.modpulse.modpulse.client.response.ModrinthMod;
import com.modpulse.modpulse.models.UniversalMod;
import org.springframework.data.mongodb.core.aggregation.ArithmeticOperators;
import org.springframework.stereotype.Component;

@Component
public class ModrinthMapper {
    public UniversalMod toUniversalMod(ModrinthMod modrinthMod){
        UniversalMod universalMod = new UniversalMod();
        universalMod.setName(modrinthMod.getTitle());
        universalMod.setDescription(modrinthMod.getDescription());
        universalMod.setDownloads(modrinthMod.getDownloads());
        universalMod.setFollows(modrinthMod.getFollows());
        universalMod.setIconUrl(modrinthMod.getIcon_url());
        universalMod.setSourceApi("modrinth");
        universalMod.setExternalId(modrinthMod.getProject_id());

        return universalMod;

    }
}
