package alanmodu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class AlanModu implements ClientModInitializer {
    static final float SURE = 22.5f; // efektin toplam süresi (saniye)

    private static long baslangic = -1;
    private static Vec3 ileri = new Vec3(0, 0, 1);
    private static SimpleSoundInstance muzik;

    /** Efekt açıksa geçen süre (saniye), kapalıysa -1. */
    static float zaman() {
        if (baslangic < 0) return -1;
        float t = (System.nanoTime() - baslangic) / 1.0e9f;
        return t > SURE ? -1 : t;
    }

    static Vec3 ileri() { return ileri; }

    @Override
    public void onInitializeClient() {
        KeyMapping.Category kategori = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("alanmodu", "genel"));
        KeyMapping tus = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.alanmodu.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, kategori));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (tus.consumeClick()) {
                if (zaman() >= 0) kapat(mc); else ac(mc);
            }
            if (baslangic >= 0 && (mc.level == null || zaman() < 0)) kapat(mc);
            if (zaman() >= 0) Sozler.tick(mc, zaman());
        });

        WorldRenderEvents.BEFORE_ENTITIES.register(Gokyuzu::ciz);
        WorldRenderEvents.AFTER_ENTITIES.register(Sozler::ciz);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("alanmodu", "yazi"), (g, delta) -> {
            float t = zaman();
            if (t < 4.8f || t > 9f) return;
            g.drawCenteredString(Minecraft.getInstance().font, "無量空処", g.guiWidth() / 2, 18, 0xFFFFFFFF);
        });
    }

    private static void ac(Minecraft mc) {
        if (mc.player == null) return;
        Vec3 bakis = mc.player.getViewVector(1.0f);
        ileri = new Vec3(bakis.x, 0.1, bakis.z).normalize();
        baslangic = System.nanoTime();
        Sozler.yukle();
        muzik = SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath("alanmodu", "muzik")), 1.0f, 1.0f);
        mc.getSoundManager().play(muzik);
    }

    private static void kapat(Minecraft mc) {
        baslangic = -1;
        Sozler.temizle();
        if (muzik != null) mc.getSoundManager().stop(muzik);
        muzik = null;
    }
}
