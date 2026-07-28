package com.modpulse.modpulse.client.response;


import lombok.Data;

import java.util.List;

@Data
public class ModrinthSearchResponse {
    private List<ModrinthMod> hits;
    private int total_hits;
    private int offest;
    private int limit;
}
