package com.modpulse.modpulse.client.response;

import lombok.Data;

import java.util.List;


@Data
public class ModrinthMod {
    private String project_id;
    private String title;
    private String description;
    private String icon_url;
    private int downloads;
    private int follows;
    private String slug;
    private String date_modified;
    private String author;
    private String date_created;
    private List<String> categories;
    private String project_type;
    private String license;
    private String client_side;
    private String server_side;

}

