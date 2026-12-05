package dev.studioactors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Actor data for the currently open replay, saved as JSON next to Flashback's data. */
public final class ActorStore {
    public static final class Key { public int tick; public double x, y, z; public float yaw, pitch; }
    public static final class Actor {
        public UUID id = UUID.randomUUID();
        public String name = "Actor";
        public List<Key> keys = new ArrayList<>();
        public void put(Key k) {
            keys.removeIf(o -> o.tick == k.tick);
            keys.add(k);
            keys.sort(Comparator.comparingInt(o -> o.tick));
        }
    }
    private static final class Data { List<Actor> actors = new ArrayList<>(); }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static UUID boundReplay = null;
    public static List<Actor> actors = new ArrayList<>();

    private static Path path(UUID replay) {
        return FabricLoader.getInstance().getGameDir().resolve("flashback").resolve("studio_actors").resolve(replay + ".json");
    }

    /** Loads the actors of the given replay (no-op if already bound). */
    public static void bind(UUID replay) {
        if (replay.equals(boundReplay)) return;
        boundReplay = replay;
        actors = new ArrayList<>();
        try {
            Path p = path(replay);
            if (Files.exists(p)) {
                Data d = GSON.fromJson(Files.readString(p), Data.class);
                if (d != null && d.actors != null) actors = d.actors;
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void unbind() { boundReplay = null; actors = new ArrayList<>(); }

    public static void save() {
        if (boundReplay == null) return;
        try {
            Path p = path(boundReplay);
            Files.createDirectories(p.getParent());
            Data d = new Data(); d.actors = actors;
            Files.writeString(p, GSON.toJson(d));
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** Pose at a replay tick, or null when the actor is not present at that time. */
    public static Key sample(Actor a, double tick) {
        List<Key> k = a.keys;
        if (k.isEmpty() || tick < k.get(0).tick || tick > k.get(k.size() - 1).tick) return null;
        for (int i = 0; i < k.size(); i++) {
            Key b = k.get(i);
            if (i + 1 == k.size() || tick <= k.get(i + 1).tick) {
                if (i + 1 == k.size()) return b;
                Key n = k.get(i + 1);
                double t = n.tick == b.tick ? 0 : (tick - b.tick) / (double) (n.tick - b.tick);
                Key r = new Key();
                r.tick = (int) tick;
                r.x = b.x + (n.x - b.x) * t; r.y = b.y + (n.y - b.y) * t; r.z = b.z + (n.z - b.z) * t;
                float dy = ((n.yaw - b.yaw) % 360f + 540f) % 360f - 180f;
                r.yaw = b.yaw + dy * (float) t;
                r.pitch = b.pitch + (n.pitch - b.pitch) * (float) t;
                return r;
            }
        }
        return null;
    }
}
