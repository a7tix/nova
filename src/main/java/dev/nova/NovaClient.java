package dev.nova;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class NovaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Modules.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("nova_visuals", "main"));
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Открыть меню Nova", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_0, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
        });

        // Два рабочих HUD-модуля в качестве примера
        HudElementRegistry.addLast(Identifier.of("nova_visuals", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;
            int y = 6;
            if (Modules.enabled("FPS")) {
                ctx.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), 6, y, 0xFFFFFFFF);
                y += 11;
            }
            if (Modules.enabled("Coordinates")) {
                String pos = String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
                ctx.drawTextWithShadow(mc.textRenderer, pos, 6, y, 0xFFFFFFFF);
            }
        });
    }
}
