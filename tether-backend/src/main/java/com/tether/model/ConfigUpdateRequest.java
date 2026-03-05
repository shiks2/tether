package com.tether.model;

import lombok.Data;
import java.util.Map;

@Data
public class ConfigUpdateRequest {
    private String key;
    private Map<String, Object> value;
    private GameEnvironment environment;
}
