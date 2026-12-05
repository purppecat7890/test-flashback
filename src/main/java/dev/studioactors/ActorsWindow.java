package dev.studioactors;

import com.moulberry.flashback.playback.ReplayServer;
import imgui.moulberry90.ImGui;
import imgui.moulberry90.flag.ImGuiWindowFlags;
import imgui.moulberry90.type.ImString;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** The "Actors" window shown inside Flashback's editor. */
public final class ActorsWindow {
    private static final ImString newName = new ImString("Actor", 64);
    private static int selected = -1;

    public static void render() {
        ReplayServer rs = ActorRuntime.replay();
        if (rs == null) return;
        if (!ImGui.begin("Actors", ImGuiWindowFlags.AlwaysAutoResize)) { ImGui.end(); return; }

        int tick = rs.getReplayTick();
        ImGui.text("Replay tick: " + tick + " / " + rs.getTotalReplayTicks());
        ImGui.separator();

        ImGui.inputText("Name", newName);
        if (ImGui.button("Add actor")) {
            ActorStore.Actor a = new ActorStore.Actor();
            a.name = newName.get().isBlank() ? "Actor" : newName.get();
            ActorStore.actors.add(a);
            selected = ActorStore.actors.size() - 1;
            ActorStore.save();
        }
        ImGui.separator();

        for (int i = 0; i < ActorStore.actors.size(); i++) {
            ActorStore.Actor a = ActorStore.actors.get(i);
            ImGui.pushID(i);
            if (ImGui.selectable(a.name + "  (" + a.keys.size() + " keys)", i == selected)) selected = i;
            ImGui.popID();
        }

        if (selected >= 0 && selected < ActorStore.actors.size()) {
            ActorStore.Actor a = ActorStore.actors.get(selected);
            ImGui.separator();
            ImGui.text("Selected: " + a.name);
            if (ImGui.button("Key at camera (3 blocks ahead)")) {
                var cam = Minecraft.getInstance().gameRenderer.getMainCamera();
                Vec3 look = Vec3.directionFromRotation(cam.getXRot(), cam.getYRot());
                Vec3 p = cam.getPosition().add(look.x * 3, 0, look.z * 3);
                ActorStore.Key k = new ActorStore.Key();
                k.tick = tick; k.x = p.x; k.y = p.y - 1.62; k.z = p.z;
                k.yaw = cam.getYRot() + 180f; k.pitch = 0f; // faces the camera
                a.put(k);
                ActorStore.save();
            }
            int remove = -1;
            for (int j = 0; j < a.keys.size(); j++) {
                ActorStore.Key k = a.keys.get(j);
                ImGui.pushID(1000 + j);
                ImGui.text(String.format("t=%d  (%.1f, %.1f, %.1f)", k.tick, k.x, k.y, k.z));
                ImGui.sameLine();
                if (ImGui.button("x")) remove = j;
                ImGui.popID();
            }
            if (remove >= 0) { a.keys.remove(remove); ActorStore.save(); }
            if (ImGui.button("Delete actor")) {
                ActorRuntime.forget(a.id);
                ActorStore.actors.remove(selected);
                selected = -1;
                ActorStore.save();
            }
        }
        ImGui.end();
    }
}
