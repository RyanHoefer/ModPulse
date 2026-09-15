package com.modpulse.modpulse.models;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.CompoundIndex;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Document(collection = "mods")
@CompoundIndex(name = "external_source_unique", def = "{'externalId': 1, 'sourceApi': 1}", unique = true)
public class UniversalMod {
    private String id;
    /**
     * id from the source platform
     */
    private String externalId;
    private String name;
    private String description;
    private String iconUrl;
    private int downloads;
    private int follows;
    private String slug;
    private OffsetDateTime date_modified;
    private String author;
    private OffsetDateTime date_created;
    private List<String> categories;
    private String project_type;
    private String license;
    private String client_side;
    private String server_side;



    /**
     * custom score field made from algorithm
     */
    private int score;

    /**
     * what platform the mod is from
     */
    private String sourceApi;






}
