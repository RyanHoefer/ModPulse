package com.modpulse.modpulse.client.response;

import lombok.Data;

import java.util.List;


@Data
public class ModrinthMod {
    private String project_id;
    private String slug;
    private String title;
    private String description;
    private List<String> categories;
    private int downloads;
    private int follows;
    private String icon_url;
    private String date_created;
    private String date_modified;
    private String latest_version;
    private String license;
    private String client_side;
    private String server_side;
    private String project_type;
    private String author;
}

