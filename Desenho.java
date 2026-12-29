package com.exemplo.ravenboss.client;

import com.exemplo.ravenboss.RavenBoss;
import com.exemplo.ravenboss.RavenMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class Desenho extends MobRenderer<RavenBoss, Modelo> {
    private static final ResourceLocation PELE = new ResourceLocation(RavenMod.MODID, "textures/entity/raven.png");
    private static final RenderType OLHOS =
            RenderType.eyes(new ResourceLocation(RavenMod.MODID, "textures/entity/olhos.png"));

    public Desenho(EntityRendererProvider.Context contexto) {
        super(contexto, new Modelo(contexto.bakeLayer(EventosCliente.CAMADA)), 0.9F);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return OLHOS;
            }
        });
    }

    @Override
    protected void scale(RavenBoss boss, PoseStack pose, float parcial) {
        pose.scale(1.55F, 1.55F, 1.55F);
    }

    /** Sem o tombo padrão: a animação de morte é própria. */
    @Override
    protected float getFlipDegrees(RavenBoss boss) {
        return 0;
    }

    @Override
    public ResourceLocation getTextureLocation(RavenBoss boss) {
        return PELE;
    }
}
