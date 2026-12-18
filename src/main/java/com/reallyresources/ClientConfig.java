package com.reallyresources;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("really-resources.json");

    public boolean hudEnabled = true;
    public boolean fullbrightEnabled = false;
    public boolean markersEnabled = true;
    public boolean performanceMode = false;
    public int hudX = 8;
    public int hudY = 8;
    public List<Waypoint> markers = new ArrayList<>();

    public static ClientConfig load() {
        try {
            if (Files.exists(FILE)) {
                ClientConfig loaded = GSON.fromJson(Files.readString(FILE), ClientConfig.class);
                if (loaded != null) return loaded;
            }
        } catch (Exception e) {
            ReallyResources.LOGGER.warn("Could not read client config; using defaults", e);
        }
        ClientConfig config = new ClientConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            ReallyResources.LOGGER.error("Could not save client config", e);
        }
    }

    public void addMarker(double x, double y, double z, String dimension) {
        markers.add(new Waypoint("Метка " + (markers.size() + 1), x, y, z, dimension));
        save();
    }

    public static final class Waypoint {
        public String name;
        public double x, y, z;
        public String dimension;

        public Waypoint(String name, double x, double y, double z, String dimension) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.dimension = dimension;
        }
    }
}
