package com.exemplo.ravenboss.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/gerar.py a partir de tools/modelo.py. */
final class Malha {
    static LayerDefinition criar() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition hips = raiz.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -1F, -2F, 7F, 3F, 4F, new CubeDeformation(0.3F)),
                PartPose.offset(0F, 11F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -5F, -1.8F, 6F, 5F, 3.6F)
                .texOffs(0, 0).addBox(-3.8F, -11F, -2.2F, 7.6F, 6F, 4.4F)
                .texOffs(64, 96).addBox(-3.6F, -5F, -2.1F, 7.2F, 1.5F, 4.2F)
                .texOffs(0, 0).addBox(-5.2F, -11.6F, -2.6F, 10.4F, 2.5F, 5.2F)
                .texOffs(0, 0).addBox(-5.5F, -9.5F, 1F, 3F, 3F, 1.8F)
                .texOffs(0, 0).addBox(2.6F, -9.5F, 1F, 3F, 4F, 1.8F)
                .texOffs(0, 0).addBox(-1.5F, -9F, 1.8F, 3F, 6F, 1F)
                .texOffs(64, 96).addBox(-2F, -10F, -2.8F, 1.5F, 3F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F)
                .texOffs(0, 64).addBox(-4.4F, -9F, -3.6F, 8.8F, 3F, 8.4F)
                .texOffs(0, 64).addBox(-4.6F, -7F, 0.4F, 9.2F, 8F, 4.4F)
                .texOffs(0, 64).addBox(-4.8F, -6F, -2F, 1.4F, 8F, 3F)
                .texOffs(0, 64).addBox(3.4F, -6F, -2F, 1.4F, 6F, 3F)
                .texOffs(0, 64).addBox(-3F, -11F, -2F, 3F, 2F, 3F)
                .texOffs(0, 64).addBox(1F, -10.5F, 0F, 2.5F, 2F, 3F)
                .texOffs(0, 64).addBox(-1F, -10F, 2F, 3F, 1.5F, 3F)
                .texOffs(0, 64).addBox(3F, -9.8F, -3F, 2F, 2F, 2F)
                .texOffs(0, 64).addBox(-5F, -9F, 1F, 2F, 3F, 3F)
                .texOffs(0, 64).addBox(-4F, -8.4F, -4.5F, 3F, 2F, 1F)
                .texOffs(0, 64).addBox(0F, -8.6F, -4.6F, 4F, 1.6F, 1F)
                .texOffs(0, 64).addBox(-4F, 1F, 1.5F, 3F, 4F, 3F)
                .texOffs(0, 64).addBox(1F, 1F, 2F, 2.5F, 6F, 2.5F)
                .texOffs(0, 64).addBox(-1F, 1F, 3F, 2F, 3F, 2F),
                PartPose.offset(0F, -11F, 0F));
        PartDefinition eyes = head.addOrReplaceChild("eyes", CubeListBuilder.create()
                .texOffs(0, 120).addBox(-3F, -4F, -4.3F, 2F, 1F, 0.3F)
                .texOffs(0, 120).addBox(1F, -4F, -4.3F, 2F, 1F, 0.3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rArm = torso.addOrReplaceChild("rArm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F)
                .texOffs(0, 0).addBox(-2F, -1.6F, -2F, 4F, 4F, 4F, new CubeDeformation(0.1F))
                .texOffs(0, 0).addBox(-2.6F, 2.4F, -1.8F, 2.4F, 2F, 3F),
                PartPose.offset(-5.0F, -9.5F, 0F));
        PartDefinition rFore = rArm.addOrReplaceChild("rFore", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.4F, 0F, -1.4F, 2.8F, 7F, 2.8F)
                .texOffs(0, 0).addBox(-1.6F, 4F, -1.6F, 3.2F, 1.4F, 3.2F)
                .texOffs(64, 0).addBox(-1.3F, 6.6F, -1.3F, 2.6F, 2F, 2.6F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition rLeg = hips.addOrReplaceChild("rLeg", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.7F, 0F, -1.7F, 3.4F, 6F, 3.4F),
                PartPose.offset(-1.9F, 1F, 0F));
        PartDefinition rShin = rLeg.addOrReplaceChild("rShin", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(0, 0).addBox(-1.7F, 5F, -2.2F, 3.4F, 2F, 3.9F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition lArm = torso.addOrReplaceChild("lArm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F)
                .texOffs(0, 0).addBox(-2F, -1.6F, -2F, 4F, 4F, 4F, new CubeDeformation(0.1F))
                .texOffs(0, 0).addBox(-1.0F, 2.4F, -1.8F, 2.4F, 2F, 3F),
                PartPose.offset(5.0F, -9.5F, 0F));
        PartDefinition lFore = lArm.addOrReplaceChild("lFore", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.4F, 0F, -1.4F, 2.8F, 7F, 2.8F)
                .texOffs(0, 0).addBox(-1.6F, 4F, -1.6F, 3.2F, 1.4F, 3.2F)
                .texOffs(64, 0).addBox(-1.3F, 6.6F, -1.3F, 2.6F, 2F, 2.6F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition lLeg = hips.addOrReplaceChild("lLeg", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.7F, 0F, -1.7F, 3.4F, 6F, 3.4F),
                PartPose.offset(1.9F, 1F, 0F));
        PartDefinition lShin = lLeg.addOrReplaceChild("lShin", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(0, 0).addBox(-1.7F, 5F, -2.2F, 3.4F, 2F, 3.9F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition skirtBack = hips.addOrReplaceChild("skirtBack", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.4F, 0F, -0.2F, 2.2F, 10F, 0.8F)
                .texOffs(0, 0).addBox(-3.9000000000000004F, 10F, -0.2F, 1.1F, 1.8F, 0.8F)
                .texOffs(0, 0).addBox(-2.2F, 0F, -0.2F, 2.2F, 8F, 0.8F)
                .texOffs(0, 0).addBox(-1.7000000000000002F, 8F, -0.2F, 1.1F, 1.8F, 0.8F)
                .texOffs(0, 0).addBox(0F, 0F, -0.2F, 2.2F, 11F, 0.8F)
                .texOffs(0, 0).addBox(0.5F, 11F, -0.2F, 1.1F, 1.8F, 0.8F)
                .texOffs(0, 0).addBox(2.2F, 0F, -0.2F, 2.2F, 7.5F, 0.8F)
                .texOffs(0, 0).addBox(2.7F, 7.5F, -0.2F, 1.1F, 1.8F, 0.8F),
                PartPose.offset(0F, 1F, 2F));
        PartDefinition skirtLeft = hips.addOrReplaceChild("skirtLeft", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.2F, 0F, -2.4F, 0.8F, 7F, 2.1F)
                .texOffs(0, 0).addBox(-0.2F, 7F, -2.0F, 0.8F, 1.6F, 1.1F)
                .texOffs(0, 0).addBox(-0.2F, 0F, -0.3F, 0.8F, 9F, 2.1F)
                .texOffs(0, 0).addBox(-0.2F, 9F, 0.10000000000000003F, 0.8F, 1.6F, 1.1F)
                .texOffs(0, 0).addBox(-0.2F, 0F, 1.6F, 0.8F, 10F, 2.1F)
                .texOffs(0, 0).addBox(-0.2F, 10F, 2.0F, 0.8F, 1.6F, 1.1F),
                PartPose.offset(3.6F, 1F, 0F));
        PartDefinition skirtRight = hips.addOrReplaceChild("skirtRight", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.6F, 0F, -2.4F, 0.8F, 8F, 2.1F)
                .texOffs(0, 0).addBox(-0.6F, 8F, -2.0F, 0.8F, 1.6F, 1.1F)
                .texOffs(0, 0).addBox(-0.6F, 0F, -0.3F, 0.8F, 10F, 2.1F)
                .texOffs(0, 0).addBox(-0.6F, 10F, 0.10000000000000003F, 0.8F, 1.6F, 1.1F)
                .texOffs(0, 0).addBox(-0.6F, 0F, 1.6F, 0.8F, 8.5F, 2.1F)
                .texOffs(0, 0).addBox(-0.6F, 8.5F, 2.0F, 0.8F, 1.6F, 1.1F),
                PartPose.offset(-3.6F, 1F, 0F));
        PartDefinition skirtFront = hips.addOrReplaceChild("skirtFront", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.4F, 0F, -0.6F, 2.2F, 6F, 0.8F)
                .texOffs(0, 0).addBox(2.2F, 0F, -0.6F, 2.2F, 5F, 0.8F)
                .texOffs(0, 0).addBox(-2.2F, 0F, -0.5F, 4.4F, 2.5F, 0.8F)
                .texOffs(0, 0).addBox(-4F, 6F, -0.6F, 1.2F, 2F, 0.8F)
                .texOffs(0, 0).addBox(2.8F, 5F, -0.6F, 1F, 2F, 0.8F),
                PartPose.offset(0F, 1F, -2F));
        PartDefinition sword = rFore.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.7F, -0.8F, -2F, 1.4F, 1.6F, 7F)
                .texOffs(64, 96).addBox(-1.2F, -1.3F, 5F, 2.4F, 2.6F, 2F)
                .texOffs(64, 96).addBox(-1F, -5F, -4F, 2F, 10F, 2F)
                .texOffs(64, 64).addBox(-0.6F, -3.6F, -34F, 1.2F, 7.2F, 30F)
                .texOffs(64, 64).addBox(-0.6F, -2.6F, -37F, 1.2F, 5F, 3F)
                .texOffs(64, 64).addBox(-0.6F, -1F, -39.5F, 1.2F, 2.4F, 2.5F)
                .texOffs(64, 96).addBox(-0.8F, -0.6F, -30F, 1.6F, 1.2F, 26F),
                PartPose.offset(0F, 7.5F, 0F));
        return LayerDefinition.create(malha, 128, 128);
    }
}
