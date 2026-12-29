package com.exemplo.ravenboss.client;

import com.exemplo.ravenboss.Golpes;
import com.exemplo.ravenboss.RavenBoss;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class Modelo extends EntityModel<RavenBoss> {
    private final ModelPart raiz, quadril, tronco, cabeca, bd, ad, espada, be, ae, pd, cd, pe, ce;
    private final ModelPart saiaTras, saiaEsq, saiaDir, saiaFrente;

    public Modelo(ModelPart raiz) {
        this.raiz = raiz;
        quadril = raiz.getChild("hips");
        tronco = quadril.getChild("torso");
        cabeca = tronco.getChild("head");
        bd = tronco.getChild("rArm");
        ad = bd.getChild("rFore");
        espada = ad.getChild("sword");
        be = tronco.getChild("lArm");
        ae = be.getChild("lFore");
        pd = quadril.getChild("rLeg");
        cd = pd.getChild("rShin");
        pe = quadril.getChild("lLeg");
        ce = pe.getChild("lShin");
        saiaTras = quadril.getChild("skirtBack");
        saiaEsq = quadril.getChild("skirtLeft");
        saiaDir = quadril.getChild("skirtRight");
        saiaFrente = quadril.getChild("skirtFront");
    }

    @Override
    public void setupAnim(RavenBoss boss, float passo, float forca, float idade, float olharY, float olharX) {
        float parcial = idade - boss.tickCount;
        float[] p = Golpes.pose(boss.golpe(), boss.tempo + parcial);
        if (boss.deathTime > 0) { // ajoelha devagar, apoiada na espada
            float f = Math.min(1, (boss.deathTime + parcial) / 35);
            float[] fim = p.clone();
            fim[Golpes.ALTURA] = 6;
            fim[Golpes.TRONCO_X] = 0.6F;
            fim[Golpes.CABECA] = 0.7F;
            fim[Golpes.BD_X] = -0.9F;
            fim[Golpes.ESPADA_X] = 1.9F;
            fim[Golpes.PD_X] = -1.4F;
            fim[Golpes.CD_X] = 1.6F;
            fim[Golpes.PE_X] = 0.1F;
            fim[Golpes.CE_X] = 1.5F;
            for (int i = 0; i < Golpes.CANAIS; i++) p[i] = Mth.lerp(f, p[i], fim[i]);
        }
        boolean livre = boss.golpe() == Golpes.NADA && boss.deathTime == 0;
        float andar = livre ? Math.min(1, forca * 2) : 0;
        float ciclo = passo * 0.55F;
        float respira = Mth.sin(idade * 0.07F);

        quadril.y = 11 + p[Golpes.ALTURA] + andar * Math.abs(Mth.cos(ciclo)) * 0.8F;
        quadril.yRot = p[Golpes.QUADRIL];
        tronco.xRot = p[Golpes.TRONCO_X] + respira * 0.02F + andar * 0.1F;
        tronco.yRot = p[Golpes.TRONCO_Y] + andar * Mth.sin(ciclo) * 0.1F;
        tronco.zRot = p[Golpes.TRONCO_Z];
        cabeca.xRot = p[Golpes.CABECA] + (livre ? olharX * Mth.DEG_TO_RAD : 0);
        cabeca.yRot = livre ? olharY * Mth.DEG_TO_RAD : -p[Golpes.TRONCO_Y] * 0.7F;
        bd.xRot = p[Golpes.BD_X] + respira * 0.03F;
        bd.yRot = p[Golpes.BD_Y];
        bd.zRot = p[Golpes.BD_Z];
        ad.xRot = p[Golpes.AD_X];
        espada.xRot = p[Golpes.ESPADA_X];
        espada.yRot = p[Golpes.ESPADA_Y];
        be.xRot = p[Golpes.BE_X] + andar * Mth.cos(ciclo) * 0.35F;
        be.yRot = p[Golpes.BE_Y];
        be.zRot = p[Golpes.BE_Z] - respira * 0.04F;
        ae.xRot = p[Golpes.AE_X];
        pd.xRot = p[Golpes.PD_X] + andar * Mth.cos(ciclo) * 0.6F;
        cd.xRot = p[Golpes.CD_X] + andar * Math.max(0, Mth.sin(ciclo)) * 0.7F;
        pe.xRot = p[Golpes.PE_X] - andar * Mth.cos(ciclo) * 0.6F;
        ce.xRot = p[Golpes.CE_X] + andar * Math.max(0, -Mth.sin(ciclo)) * 0.7F;
        // a saia acompanha as pernas e balança um pouco
        float vento = Mth.sin(idade * 0.11F) * 0.05F;
        saiaFrente.xRot = Math.min(0, Math.min(pd.xRot, pe.xRot)) - 0.03F;
        saiaTras.xRot = Math.max(0, Math.max(pd.xRot, pe.xRot)) + 0.08F + vento + andar * 0.2F;
        saiaDir.zRot = 0.08F + vento;
        saiaEsq.zRot = -0.08F - vento;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int luz, int overlay, float r, float g, float b,
                               float a) {
        raiz.render(pose, vc, luz, overlay, r, g, b, a);
    }
}
