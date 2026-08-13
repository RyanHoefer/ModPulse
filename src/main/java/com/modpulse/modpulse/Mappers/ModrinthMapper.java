package com.modpulse.modpulse.Mappers;

import com.modpulse.modpulse.client.response.ModrinthMod;
import com.modpulse.modpulse.models.UniversalMod;
import org.springframework.data.mongodb.core.aggregation.ArithmeticOperators;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class ModrinthMapper {
    public UniversalMod toUniversalMod(ModrinthMod modrinthMod){
        UniversalMod universalMod = new UniversalMod();
        universalMod.setExternalId(modrinthMod.getProject_id());
        universalMod.setName(modrinthMod.getTitle());
        universalMod.setDescription(modrinthMod.getDescription());
        universalMod.setIconUrl(modrinthMod.getIcon_url());
        universalMod.setDownloads(modrinthMod.getDownloads());
        universalMod.setFollows(modrinthMod.getFollows());
        universalMod.setSlug(modrinthMod.getSlug());
        universalMod.setDate_modified(OffsetDateTime.parse(modrinthMod.getDate_modified()));
        universalMod.setAuthor(modrinthMod.getAuthor());
        universalMod.setDate_created(OffsetDateTime.parse(modrinthMod.getDate_created()));
        universalMod.setCategories(modrinthMod.getCategories());
        universalMod.setProject_type(modrinthMod.getProject_type());
        universalMod.setLicense(modrinthMod.getLicense());
        universalMod.setClient_side(modrinthMod.getClient_side());
        universalMod.setServer_side(modrinthMod.getServer_side());
        universalMod.setSourceApi("modrinth");
        universalMod.setExternalId(modrinthMod.getProject_id());

        return universalMod;

    }
}
