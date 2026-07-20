package com.cosmos.dbd.config;

import java.util.*;

/**
 * Default implementation of Config.
 * Wraps a Map and provides typed access to configuration values.
 */
public class DefaultConfig implements Config {

    private final Map<String, Object> data;
    private final String path;

    public DefaultConfig(Map<String, Object> data) {
        this(data, "");
    }

    public DefaultConfig(Map<String, Object> data, String path) {
        this.data = data != null ? data : new HashMap<>();
        this.path = path;
    }

    @Override
    public int getInt(String key, int defaultValue) {
        Object value = data.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    @Override
    public String getString(String key, String defaultValue) {
        Object value = data.get(key);
        if (value instanceof String) {
            return (String) value;
        }
        if (value != null) {
            return value.toString();
        }
        return defaultValue;
    }

    @Override
    public boolean getBoolean(String key, boolean defaultValue) {
        Object value = data.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            String str = ((String) value).toLowerCase();
            return str.equals("true") || str.equals("yes") || str.equals("1");
        }
        return defaultValue;
    }

    @Override
    public double getDouble(String key, double defaultValue) {
        Object value = data.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<?> getList(String key) {
        Object value = data.get(key);
        if (value instanceof List) {
            return (List<?>) value;
        }
        return Collections.emptyList();
    }

    @Override
    public ConfigSection getSection(String key) {
        Object value = data.get(key);
        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> sectionData = (Map<String, Object>) value;
            String sectionPath = path.isEmpty() ? key : path + "." + key;
            return new DefaultConfigSection(sectionData, sectionPath);
        }
        return null;
    }

    @Override
    public boolean has(String key) {
        return data.containsKey(key);
    }

    @Override
    public void set(String key, Object value) {
        data.put(key, value);
    }

    @Override
    public Map<String, Object> getAll() {
        return new HashMap<>(data);
    }

    /**
     * Internal implementation of ConfigSection.
     */
    private static class DefaultConfigSection extends DefaultConfig implements ConfigSection {

        private final String sectionPath;

        DefaultConfigSection(Map<String, Object> data, String sectionPath) {
            super(data, sectionPath);
            this.sectionPath = sectionPath;
        }

        @Override
        public String getCurrentPath() {
            return sectionPath;
        }
    }
}
