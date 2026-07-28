package com.modpulse.modpulse.models;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "mods")
public class UniversalMod {
    private String id;
    private String name;
    private String description;
    private String iconUrl;
    private int rating;
    private int downloads;
    private int follows;
    private String sourceApi;
    private String externalId;




}
