package alanmodu;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** config/alanmodu_sozler.txt içindeki kelimeleri dünyada uçuşturur. */
final class Sozler {
    private record Kelime(float zaman, String metin) {}
    private record Ucan(float dogum, String metin, Vec3 yer) {}

    // [dakika:saniye.salise] satır   (.lrc biçimi)
    private static final Pattern SATIR = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)](.*)");
    private static final List<Kelime> liste = new ArrayList<>();
    private static final List<Ucan> ucanlar = new ArrayList<>();
    private static final Random r = new Random();
    private static int sira;

    static void yukle() {
        temizle();
        Path yol = FabricLoader.getInstance().getConfigDir().resolve("alanmodu_sozler.txt");
        try {
            if (!Files.exists(yol)) {
                Files.writeString(yol, "[00:01.00] buraya kendi sözlerini yaz\n"
                        + "[00:05.00] her satır bir zaman ile başlar\n"
                        + "[00:09.00] kelimeler sırayla ekranda belirir\n", StandardCharsets.UTF_8);
            }
            for (String s : Files.readAllLines(yol, StandardCharsets.UTF_8)) {
                Matcher e = SATIR.matcher(s.trim());
                if (!e.matches() || e.group(3).isBlank()) continue;
                float bas = Integer.parseInt(e.group(1)) * 60 + Float.parseFloat(e.group(2));
                String[] k = e.group(3).trim().split("\\s+");
                for (int i = 0; i < k.length; i++) liste.add(new Kelime(bas + i * 0.35f, k[i]));
            }
        } catch (IOException ex) {
            System.err.println("[alanmodu] sözler okunamadı: " + ex.getMessage());
        }
        liste.sort(Comparator.comparingDouble(Kelime::zaman));
    }

    static void temizle() {
        liste.clear();
        ucanlar.clear();
        sira = 0;
    }

    static void tick(Minecraft mc, float t) {
        if (mc.player == null) return;
        while (sira < liste.size() && liste.get(sira).zaman() <= t) {
            Vec3 bak = mc.player.getViewVector(1.0f);
            Vec3 sag = bak.cross(new Vec3(0, 1, 0)).normalize();
            Vec3 yer = mc.player.getEyePosition()
                    .add(bak.scale(5))
                    .add(sag.scale((r.nextDouble() - 0.5) * 6))
                    .add(0, (r.nextDouble() - 0.4) * 2.5, 0);
            ucanlar.add(new Ucan(t, liste.get(sira).metin(), yer));
            sira++;
        }
        ucanlar.removeIf(u -> t - u.dogum() > 1.5f);
    }

    static void ciz(WorldRenderContext ctx) {
        float t = AlanModu.zaman();
        if (t < 0 || ucanlar.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        Camera kamera = mc.gameRenderer.getMainCamera();
        MultiBufferSource.BufferSource kaynak = mc.renderBuffers().bufferSource();
        PoseStack p = ctx.matrices();
        for (Ucan u : ucanlar) {
            float yas = t - u.dogum();
            Vec3 konum = u.yer().subtract(kamera.position()).add(0, yas * 0.15, 0);
            int alfa = (int) (255 * Math.max(0.05f, Math.min(1f, (1.5f - yas) * 2)));
            p.pushPose();
            p.translate(konum.x, konum.y, konum.z);
            p.mulPose(kamera.rotation());
            p.scale(0.03f, -0.03f, 0.03f);
            mc.font.drawInBatch(u.metin(), -mc.font.width(u.metin()) / 2f, 0, (alfa << 24) | 0xFFFFFF, true,
                    p.last().pose(), kaynak, Font.DisplayMode.SEE_THROUGH, 0, 0xF000F0);
            p.popPose();
        }
        kaynak.endBatch();
    }
}
