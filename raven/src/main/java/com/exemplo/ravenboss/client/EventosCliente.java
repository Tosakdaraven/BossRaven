package com.exemplo.ravenboss.client;

import com.exemplo.ravenboss.Golpes;
import com.exemplo.ravenboss.RavenBoss;
import com.exemplo.ravenboss.RavenMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class EventosCliente {
    static final ModelLayerLocation CAMADA =
            new ModelLayerLocation(new ResourceLocation(RavenMod.MODID, "raven"), "main");

    @Mod.EventBusSubscriber(modid = RavenMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registro {
        @SubscribeEvent
        public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(CAMADA, Malha::criar);
        }

        @SubscribeEvent
        public static void desenhos(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(RavenMod.RAVEN.get(), Desenho::new);
        }
    }

    /** Tremor de tela quando um golpe pesado acerta por perto. */
    @Mod.EventBusSubscriber(modid = RavenMod.MODID, value = Dist.CLIENT)
    public static final class Tremor {
        private static float forca;

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            Minecraft mc = Minecraft.getInstance();
            if (event.phase != TickEvent.Phase.END || mc.level == null || mc.player == null || mc.isPaused()) return;
            forca *= 0.8F;
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof RavenBoss boss && Golpes.impacto(boss.golpe(), boss.tempo)) {
                    forca = Math.max(forca, 3 * Math.max(0, 1 - boss.distanceTo(mc.player) / 24));
                }
            }
        }

        @SubscribeEvent
        public static void camera(ViewportEvent.ComputeCameraAngles event) {
            if (forca < 0.05F) return;
            double t = System.currentTimeMillis() / 25.0;
            event.setPitch(event.getPitch() + (float) Math.sin(t * 1.3) * forca);
            event.setRoll(event.getRoll() + (float) Math.sin(t) * forca);
        }
    }
}
