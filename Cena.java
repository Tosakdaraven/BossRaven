package com.exemplo.ravenboss.client;

import com.exemplo.ravenboss.Rede;
import com.exemplo.ravenboss.RavenMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Cutscenes: uma câmera invisível passeia enquanto o jogador assiste. */
@Mod.EventBusSubscriber(modid = RavenMod.MODID, value = Dist.CLIENT)
public final class Cena {
    private static int tipo, bossId, tempo;
    private static ArmorStand camera;
    private static Vec3 foco, lado, rumo;

    public static void comecar(int novoTipo, int boss) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        terminar();
        tipo = novoTipo;
        bossId = boss;
        tempo = 0;
        foco = null;
    }

    private static void terminar() {
        Minecraft mc = Minecraft.getInstance();
        if (camera != null && mc.player != null) mc.setCameraEntity(mc.player);
        camera = null;
        tipo = 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.START || tipo == 0 || mc.isPaused()) return;
        LocalPlayer jogador = mc.player;
        if (mc.level == null || jogador == null || !jogador.isAlive()) {
            terminar();
            return;
        }
        Entity boss = mc.level.getEntity(bossId);
        int duracao = tipo == Rede.ENTRADA ? 160 : 150;
        // espera a chefe chegar ao cliente depois do teleporte
        if (boss == null && camera == null && tempo < 30) {
            tempo++;
            return;
        }
        if (tempo >= duracao || boss == null && tipo == Rede.ENTRADA) {
            terminar();
            return;
        }
        if (boss != null) {
            foco = boss.position();
            rumo = Vec3.directionFromRotation(0, boss.getYRot());
            lado = new Vec3(-rumo.z, 0, rumo.x);
        }
        if (foco == null) return;

        Vec3 olho, alvo;
        if (tipo == Rede.ENTRADA) {
            if (tempo < 55) { // o personagem entra andando
                jogador.setDeltaMovement(rumo.x * -0.12, jogador.getDeltaMovement().y, rumo.z * -0.12);
                Vec3 p = jogador.position();
                olho = p.add(lado.scale(3.5 - tempo * 0.04)).add(rumo.scale(2.5)).add(0, 2.2, 0);
                alvo = p.add(rumo.scale(-2)).add(0, 1.4, 0);
            } else if (tempo < 110) { // a chefe se levanta
                float f = (tempo - 55) / 55.0F;
                olho = foco.add(rumo.scale(8 - f * 3)).add(lado.scale(-3 + f * 3)).add(0, 0.8 + f, 0);
                alvo = foco.add(0, 2.2, 0);
            } else if (tempo < 135) { // rosto
                olho = foco.add(rumo.scale(3.2)).add(lado.scale(0.6)).add(0, 3.6, 0);
                alvo = foco.add(0, 3.3, 0);
            } else { // os dois frente a frente
                olho = foco.add(rumo.scale(9)).add(lado.scale(10)).add(0, 4.5, 0);
                alvo = foco.add(rumo.scale(9)).add(0, 1.5, 0);
            }
        } else {
            double a = Math.atan2(rumo.z, rumo.x) - 0.7 + tempo * 0.012;
            double raio = 7 - tempo * 0.022;
            olho = foco.add(Math.cos(a) * raio, 1.0 + tempo * 0.012, Math.sin(a) * raio);
            alvo = foco.add(0, 2.0, 0);
        }
        mover(mc, olho, alvo);
        tempo++;
    }

    private static void mover(Minecraft mc, Vec3 olho, Vec3 alvo) {
        boolean nova = camera == null;
        if (nova) camera = new ArmorStand(mc.level, olho.x, olho.y, olho.z);
        Vec3 d = alvo.subtract(olho);
        float giro = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90;
        float inclina = (float) -(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
        double y = olho.y - camera.getEyeHeight();
        camera.xo = camera.xOld = nova ? olho.x : camera.getX();
        camera.yo = camera.yOld = nova ? y : camera.getY();
        camera.zo = camera.zOld = nova ? olho.z : camera.getZ();
        float antes = nova ? giro : camera.getYRot();
        camera.xRotO = nova ? inclina : camera.getXRot();
        camera.yRotO = camera.yHeadRotO = antes;
        camera.setPos(olho.x, y, olho.z);
        float novo = antes + Mth.wrapDegrees(giro - antes);
        camera.setYRot(novo);
        camera.yHeadRot = novo;
        camera.setXRot(inclina);
        if (mc.getCameraEntity() != camera) mc.setCameraEntity(camera);
    }

    @SubscribeEvent
    public static void semHud(RenderGuiOverlayEvent.Pre event) {
        if (camera != null) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void semMao(RenderHandEvent event) {
        if (camera != null) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void faixas(RenderGuiEvent.Post event) {
        if (camera == null) return;
        GuiGraphics g = event.getGuiGraphics();
        int l = event.getWindow().getGuiScaledWidth(), a = event.getWindow().getGuiScaledHeight(), h = a / 9;
        g.fill(0, 0, l, h, 0xFF000000);
        g.fill(0, a - h, l, a, 0xFF000000);
        if (tipo == Rede.ENTRADA && tempo > 108) {
            g.drawCenteredString(Minecraft.getInstance().font, "RAVEN BOSS", l / 2, a - h - 16, 0xD070FF);
        }
    }
}
