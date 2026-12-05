package dev.studioactors;

import com.mojang.authlib.GameProfile;
import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.playback.ReplayServer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;

import java.util.*;

/** Keeps one client-side fake player per actor, positioned from the actor's keys at the replay's tick. */
public final class ActorRuntime {
    private static final Map<UUID, RemotePlayer> spawned = new HashMap<>();

    public static ReplayServer replay() { return Flashback.getReplayServer(); }

    public static void tick(Minecraft mc) {
        ReplayServer rs = replay();
        ClientLevel level = mc.level;
        if (rs == null || level == null) { spawned.clear(); ActorStore.unbind(); return; }
        ActorStore.bind(rs.getMetadata().replayIdentifier);

        double tick = rs.getPartialReplayTick();
        int idBase = -2_000_000;
        int n = 0;
        Set<UUID> live = new HashSet<>();
        for (ActorStore.Actor a : ActorStore.actors) {
            int entityId = idBase - (n++);
            ActorStore.Key pose = ActorStore.sample(a, tick);
            RemotePlayer e = spawned.get(a.id);
            if (pose == null) { remove(level, a.id, e); continue; }
            live.add(a.id);
            if (e == null || e.isRemoved() || e.level() != level) {
                e = new RemotePlayer(level, new GameProfile(a.id, a.name));
                e.setId(entityId);
                level.addEntity(e);
                spawned.put(a.id, e);
                e.moveTo(pose.x, pose.y, pose.z, pose.yaw, pose.pitch); // no smoothing on first frame
            }
            e.xo = e.xOld = e.getX(); e.yo = e.yOld = e.getY(); e.zo = e.zOld = e.getZ();
            e.yRotO = e.getYRot(); e.xRotO = e.getXRot();
            e.moveTo(pose.x, pose.y, pose.z, pose.yaw, pose.pitch);
            e.setYHeadRot(pose.yaw);
            e.setYBodyRot(pose.yaw);
            e.yHeadRotO = e.yHeadRot; e.yBodyRotO = e.yBodyRot;
        }
        for (UUID id : new ArrayList<>(spawned.keySet())) {
            if (!live.contains(id)) remove(level, id, spawned.get(id));
        }
    }

    private static void remove(ClientLevel level, UUID id, RemotePlayer e) {
        if (e != null && !e.isRemoved()) level.removeEntity(e.getId(), Entity.RemovalReason.DISCARDED);
        spawned.remove(id);
    }

    /** Removes an actor's entity right away (used when deleting an actor). */
    public static void forget(UUID id) {
        ClientLevel level = Minecraft.getInstance().level;
        RemotePlayer e = spawned.get(id);
        if (level != null) remove(level, id, e); else spawned.remove(id);
    }
}
