package com.fomdev.sconf.api;

import com.fomdev.dbs.api.YamlFileCache;
import com.fomdev.sconf.init.SpigotConfig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

public class ConfigAPI {
    private static Map<String, YamlFileCache> configs;

    public static YamlFileCache buildYamlConfig(String id, Map<String, Object> defaultValue) {
        YamlFileCache cache = new YamlFileCache("./config", id);
        cache.removeCacheEntry();
        for (String k: defaultValue.keySet()) {
            cache.append(k, defaultValue.get(k));
        }
        cache.write();

        return cache;
    }

    public static Map<String, Object> getConfigs(String id) {
        if (!configs.containsKey(id)) {
            return new HashMap<>();
        }
        return configs.get(id).get();
    }

    public static Set<String> getEntries() {
        return configs.keySet();
    }

    public static void initConfig() {
        for (File f: readConfigEntries()) {
            configs.put(f.getName().replaceAll(".yml", "").strip(), new YamlFileCache(f));
            SpigotConfig.logger.info("Found plugin config file " + f.getName());
        }
    }

    public static YamlFileCache loadConfig(String id) {
        return new YamlFileCache("./config", id);
    }

    public static Object readConfig(YamlFileCache cache, String id) {
        return cache.get(id);
    }

    public static List<File> readConfigEntries() {
        try (Stream<Path> paths = Files.walk(Paths.get("./config"))) {
            return paths.filter(Files::isRegularFile).map(Path::toFile).filter(ConfigAPI::matchYaml).toList();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static void saveAllConfig() {
        for (String k: configs.keySet()) {
            configs.get(k).write();
        }
    }

    public static void setConfigFor(String id, String path, Object value) {
        if (!configs.containsKey(id)) {
            return;
        }

        configs.get(id).append(path, value);
    }

    private static boolean matchYaml(File f) {
        return f.getName().endsWith(".yml");
    }

    static {
        configs = new HashMap<>();
    }
}