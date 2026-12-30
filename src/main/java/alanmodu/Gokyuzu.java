package alanmodu;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.Random;

/** Arazinin üstünü kaplayan, oyuncuların arkasında kalan gökyüzü efekti. */
final class Gokyuzu {
    private static final float R = 40f;

    private static final RenderType TUR = RenderType.create("alanmodu_gok", RenderSetup.builder(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("alanmodu", "pipeline/gok"))
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withDepthWrite(false)
                    .withCull(false)
                    .build()
    ).createRenderSetup());

    private static VertexConsumer vc;
    private static Matrix4f m;
    private static float solma;
    private static Vec3 f, sag, ust;

    static void ciz(WorldRenderContext ctx) {
        float t = AlanModu.zaman();
        if (t < 0) return;

        MultiBufferSource.BufferSource kaynak = Minecraft.getInstance().renderBuffers().bufferSource();
        vc = kaynak.getBuffer(TUR);
        m = ctx.matrices().last().pose();
        f = AlanModu.ileri();
        sag = f.cross(new Vec3(0, 1, 0)).normalize();
        ust = sag.cross(f).normalize();
        solma = Math.min(1f, (AlanModu.SURE - t) / 1.5f);

        if (t < 0.6f) {                    // beyaza geçiş
            kubbe(0xFFFFFF, t / 0.6f);
        } else if (t < 1.6f) {             // beyaz üstünde siyah patlama
            kubbe(0xF2F2F2, 1f);
            patlama((t - 0.6f) / 1.0f);
        } else if (t < 4.0f) {             // hız çizgileri
            kubbe(0x07000F, 1f);
            cizgiler(t);
        } else if (t < 4.8f) {             // beyaz flaş
            kubbe(0xEFEFEF, 1f);
            disk(-0.25f, 0.05f, 0f, 0.14f, 0x999999, 1f);
        } else {                           // kara delik
            kubbe(0x03050C, 1f);
            yildizlar();
            karaDelik(t);
            murekkep(Math.min(1f, (t - 5.5f) / 2.5f));
        }
        kaynak.endBatch(TUR);
    }

    /** (x, y) bakış yönüne göre ekran düzlemi koordinatı. */
    private static void nokta(double x, double y, int rgb, float a) {
        Vec3 p = f.add(sag.scale(x)).add(ust.scale(y)).normalize().scale(R);
        yaz(p, rgb, a);
    }

    private static void yaz(Vec3 p, int rgb, float a) {
        int alfa = (int) (Math.max(0f, Math.min(1f, a * solma)) * 255);
        vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor((alfa << 24) | rgb);
    }

    /** Kamerayı tamamen saran küre. */
    private static void kubbe(int rgb, float a) {
        int dilim = 24, kat = 12;
        for (int i = 0; i < kat; i++) {
            double e0 = -Math.PI / 2 + Math.PI * i / kat, e1 = -Math.PI / 2 + Math.PI * (i + 1) / kat;
            for (int j = 0; j < dilim; j++) {
                double a0 = 2 * Math.PI * j / dilim, a1 = 2 * Math.PI * (j + 1) / dilim;
                yaz(kure(a0, e0), rgb, a);
                yaz(kure(a1, e0), rgb, a);
                yaz(kure(a1, e1), rgb, a);
                yaz(kure(a0, e1), rgb, a);
            }
        }
    }

    private static Vec3 kure(double a, double e) {
        return new Vec3(Math.cos(e) * Math.cos(a), Math.sin(e), Math.cos(e) * Math.sin(a)).scale(R);
    }

    private static void patlama(float k) {
        Random r = new Random(7);
        int n = 70;
        double[] boy = new double[n];
        for (int i = 0; i < n; i++) boy[i] = (i % 2 == 0 ? 0.35 + r.nextDouble() * 0.45 : 0.18) * (0.3 + k);
        for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n;
            double r1 = boy[(i + 1) % n];
            nokta(0, 0, 0, 1);
            nokta(Math.cos(a0) * boy[i], Math.sin(a0) * boy[i], 0, 1);
            nokta(Math.cos(a1) * r1, Math.sin(a1) * r1, 0, 1);
            nokta(0, 0, 0, 1);
        }
    }

    private static void cizgiler(float t) {
        int[] renkler = {0xFF3B6B, 0x9B4DFF, 0xFFFFFF, 0x4D5BFF, 0xC2185B};
        Random r = new Random(11);
        for (int i = 0; i < 500; i++) {
            double aci = r.nextDouble() * 2 * Math.PI;
            double faz = (r.nextDouble() + t * (0.5 + r.nextDouble())) % 1.0;
            double ic = 0.04 + faz * faz * 4;
            double dis = ic * 1.7 + 0.05;
            double w = 0.004 + r.nextDouble() * 0.006;
            int c = renkler[r.nextInt(renkler.length)];
            double cos = Math.cos(aci), sin = Math.sin(aci);
            double px = -sin * w, py = cos * w;
            nokta(cos * ic, sin * ic, c, 0f);
            nokta(cos * ic, sin * ic, c, 0f);
            nokta(cos * dis + px * dis, sin * dis + py * dis, c, 1f);
            nokta(cos * dis - px * dis, sin * dis - py * dis, c, 1f);
        }
    }

    private static void yildizlar() {
        Random r = new Random(3);
        for (int i = 0; i < 700; i++) {
            double x = r.nextGaussian() * 1.2, y = r.nextGaussian() * 0.8, s = 0.002 + r.nextDouble() * 0.003;
            float a = 0.3f + r.nextFloat() * 0.6f;
            nokta(x - s, y - s, 0xFFFFFF, a);
            nokta(x + s, y - s, 0xFFFFFF, a);
            nokta(x + s, y + s, 0xFFFFFF, a);
            nokta(x - s, y + s, 0xFFFFFF, a);
        }
    }

    private static void karaDelik(float t) {
        float cx = -0.55f, cy = 0.12f;
        // dıştaki soluk halkalar
        for (int i = 0; i < 14; i++) {
            float ic = 0.27f + i * 0.028f;
            float parlak = 0.55f * (1f - i / 14f) * (0.75f + 0.25f * (float) Math.sin(t * 2 + i * 1.7));
            halka(cx, cy, ic, ic + 0.012f, i % 3 == 0 ? 0xD8C3A0 : 0x8FA6C8, parlak);
        }
        halka(cx, cy, 0.22f, 0.28f, 0xFFF4E0, 0.85f);
        disk(cx, cy, 0f, 0.225f, 0x000000, 1f);
    }

    private static void disk(float cx, float cy, float ic, float dis, int rgb, float a) {
        halka(cx, cy, ic, dis, rgb, a);
    }

    private static void halka(float cx, float cy, float ic, float dis, int rgb, float a) {
        int n = 64;
        for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n;
            nokta(cx + Math.cos(a0) * ic, cy + Math.sin(a0) * ic, rgb, a);
            nokta(cx + Math.cos(a0) * dis, cy + Math.sin(a0) * dis, rgb, a);
            nokta(cx + Math.cos(a1) * dis, cy + Math.sin(a1) * dis, rgb, a);
            nokta(cx + Math.cos(a1) * ic, cy + Math.sin(a1) * ic, rgb, a);
        }
    }

    /** Merkezden dışa doğru fışkıran beyaz mürekkep sıçramaları. */
    private static void murekkep(float k) {
        if (k <= 0) return;
        double[] kollar = {0.55, 2.45, 3.25, 3.95, 5.5};
        Random r = new Random(5);
        for (double kol : kollar) {
            for (int i = 0; i < 260; i++) {
                double u = r.nextDouble();
                double uzak = 0.08 + u * 2.6 * k;
                double yay = r.nextGaussian() * (0.02 + u * 0.13);
                double x = Math.cos(kol) * uzak - Math.sin(kol) * yay;
                double y = Math.sin(kol) * uzak + Math.cos(kol) * yay;
                double s = (0.008 + r.nextDouble() * 0.055 * (0.3 + u)) * k;
                double don = r.nextDouble() * Math.PI;
                for (int kose = 0; kose < 4; kose++) {
                    double aci = don + kose * Math.PI / 2;
                    double boy = s * (0.5 + r.nextDouble());
                    nokta(x + Math.cos(aci) * boy, y + Math.sin(aci) * boy, 0xE6E8EC, 0.97f);
                }
            }
        }
    }
}
