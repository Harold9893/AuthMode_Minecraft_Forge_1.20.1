package com.authmod.auth;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UserStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();

    private final Path filePath;
    private final Map<String, String> users = new HashMap<>();

    public UserStore() {
        this.filePath = FMLPaths.CONFIGDIR.get().resolve("authmod_users.json");
        load();
    }

    public boolean isRegistered(UUID uuid) {
        return users.containsKey(uuid.toString());
    }

    public String getHash(UUID uuid) {
        return users.get(uuid.toString());
    }

    public void register(UUID uuid, String hash) {
        users.put(uuid.toString(), hash);
        save();
    }

    private void load() {
        if (!Files.exists(filePath)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(filePath)) {
            Map<String, String> data = GSON.fromJson(reader, MAP_TYPE);
            if (data != null) {
                users.clear();
                users.putAll(data);
            }
        } catch (IOException ignored) {
        }
    }

    private void save() {
        try {
            Files.createDirectories(filePath.getParent());
        } catch (IOException ignored) {
        }
        try (Writer writer = Files.newBufferedWriter(filePath)) {
            GSON.toJson(users, MAP_TYPE, writer);
        } catch (IOException ignored) {
        }
    }
}
