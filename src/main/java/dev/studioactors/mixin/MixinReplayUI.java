package dev.studioactors.mixin;

import com.moulberry.flashback.editor.ui.ReplayUI;
import dev.studioactors.ActorsWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws our window inside Flashback's own ImGui frame, just before the frame is rendered. */
@Mixin(value = ReplayUI.class, remap = false)
public class MixinReplayUI {
    @Inject(method = "drawOverlayInternal",
            at = @At(value = "INVOKE", target = "Lcom/moulberry/flashback/editor/ui/windows/ExportDoneWindow;render()V"),
            remap = false)
    private static void studioActors$drawWindow(CallbackInfo ci) {
        ActorsWindow.render();
    }
}
