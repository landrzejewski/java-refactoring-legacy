package pl.training.exercises.m3.ex01_gympass.start.rules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record RuleConfig(String code, int priority, Map<String, String> params) {

    private static final int DEFAULT_PRIORITY = 100;

    public static List<RuleConfig> parse(String config) {
        List<RuleConfig> result = new ArrayList<>();
        for (String entry : config.split("\\|")) {
            String[] parts = entry.trim().split(";");
            Map<String, String> params = new HashMap<>();
            int priority = DEFAULT_PRIORITY;
            for (int i = 1; i < parts.length; i++) {
                String[] keyValue = parts[i].split("=");
                if (keyValue[0].equals("priority")) {
                    priority = Integer.parseInt(keyValue[1]);
                } else {
                    params.put(keyValue[0], keyValue[1]);
                }
            }
            result.add(new RuleConfig(parts[0], priority, params));
        }
        return result;
    }
}
