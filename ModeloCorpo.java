package com.observador.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** Corpo humano com acessórios próprios de cada criatura. */
public class ModeloCorpo<T extends Mob> extends HumanoidModel<T> {
    private final String nome;

    public ModeloCorpo(ModelPart root, String nome) {
        super(root);
        this.nome = nome;
    }

    @Override
    public void setupAnim(T e, float passo, float forca, float idade, float yaw, float pitch) {
        super.setupAnim(e, passo, forca, idade, yaw, pitch);
        head.zRot = 0F;
        // espasmo de cabeça de vez em quando
        if ((idade + e.getId() * 13) % 90 < 6) head.zRot = Mth.sin(idade * 3F) * 0.45F;
        float respira = Mth.sin(idade * 0.09F) * 0.06F;
        switch (nome) {
            case "noiva" -> {
                if (forca < 0.1F) { // mãos no rosto, chorando
                    rightArm.xRot = leftArm.xRot = -2.2F + respira;
                    rightArm.yRot = -0.45F;
                    leftArm.yRot = 0.45F;
                    head.xRot = 0.5F;
                } else {
                    rightArm.xRot = leftArm.xRot = -1.5F;
                }
            }
            case "enforcado" -> {
                head.zRot = 0.55F;
                rightArm.xRot = leftArm.xRot = respira;
                rightArm.zRot = 0.15F + respira;
                leftArm.zRot = -0.15F - respira;
            }
            case "enfermeira" -> {
                rightArm.xRot = -1.2F + Mth.sin(idade * 0.7F) * 0.15F;
                head.yRot += Mth.sin(idade * 0.05F) * 0.6F;
            }
            case "filho" -> {
                head.xRot += 0.2F;
                rightArm.xRot = -1.0F + Mth.sin(passo) * forca;
                leftArm.xRot = -1.0F - Mth.sin(passo) * forca;
            }
            case "augusto" -> {
                rightArm.xRot = leftArm.xRot = 0.5F;
                rightArm.zRot = -0.15F;
                leftArm.zRot = 0.15F;
            }
            case "sussurrador" -> {
                head.xRot = 0.35F;
                head.zRot = Mth.sin(idade * 0.15F) * 0.35F;
                rightArm.zRot = 0.35F + respira;
                leftArm.zRot = -0.35F - respira;
            }
            default -> {}
        }
        hat.copyFrom(head);
    }

    public static LayerDefinition criar(String nome) {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition r = mesh.getRoot();
        PartDefinition cabeca = r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4F, -8F, -4F, 8F, 8F, 8F), PartPose.ZERO);
        PartDefinition tronco = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-4F, 0F, -2F, 8F, 12F, 4F), PartPose.ZERO);
        PartDefinition bd = r.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-3F, -2F, -2F, 4F, 12F, 4F), PartPose.offset(-5F, 2F, 0F));
        PartDefinition be = r.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1F, -2F, -2F, 4F, 12F, 4F), PartPose.offset(5F, 2F, 0F));
        // dedos compridos, costelas e cabelo
        if (nome.equals("sussurrador") || nome.equals("enforcado") || nome.equals("noiva")
                || nome.equals("vulto") || nome.equals("filho")) {
            for (int i = 0; i < 3; i++) {
                caixa(bd, "dedo" + i, 40, 50, -2.5F + i * 1.5F, 10F, -1F, 1, 5, 1);
                caixa(be, "dedo" + i, 40, 50, -0.5F + i * 1.5F, 10F, -1F, 1, 5, 1);
            }
        }
        if (nome.equals("sussurrador") || nome.equals("enforcado")) {
            for (int i = 0; i < 3; i++) {
                caixa(tronco, "costela" + i, 40, 50, -3.5F, 2F + i * 3F, -2.6F, 7, 1, 1);
            }
        }
        if (nome.equals("noiva") || nome.equals("enfermeira") || nome.equals("enforcado")) {
            for (int i = 0; i < 4; i++) {
                caixa(cabeca, "cabelo" + i, 40, 50, -4.5F + (i % 2) * 8F, -6F, -3F + (i / 2) * 5F, 1, 12, 1);
            }
        }
        switch (nome) {
            case "enfermeira" -> {
                caixa(cabeca, "touca", 40, 50, -3F, -11F, -3F, 6, 3, 6);
                caixa(tronco, "saia", 0, 32, -5F, 9F, -3F, 10, 9, 6);
            }
            case "noiva" -> {
                caixa(cabeca, "veu", 32, 32, -5F, -9F, 4F, 10, 16, 1);
                caixa(cabeca, "tiara", 40, 50, -3F, -10F, -3F, 6, 2, 6);
                caixa(tronco, "saia", 0, 32, -5F, 9F, -3F, 10, 14, 6);
            }
            case "augusto" -> {
                caixa(cabeca, "aba", 0, 48, -5F, -9F, -5F, 10, 1, 10);
                caixa(cabeca, "cartola", 40, 50, -3F, -14F, -3F, 6, 5, 6);
                caixa(tronco, "casaco", 0, 32, -5F, 8F, -3F, 10, 8, 6);
            }
            case "mineiro" -> {
                caixa(cabeca, "capacete", 0, 48, -5F, -9F, -5F, 10, 2, 10);
                caixa(cabeca, "lampiao", 40, 50, -1F, -11F, -6F, 2, 2, 2);
                caixa(tronco, "mochila", 0, 32, -4F, 1F, 2F, 8, 9, 4);
            }
            case "enforcado" -> {
                caixa(cabeca, "corda", 40, 50, -1F, -20F, 1F, 2, 12, 2);
                caixa(tronco, "laco", 0, 48, -5F, -1F, -3F, 10, 1, 6);
            }
            case "filho" -> caixa(cabeca, "cabelo", 0, 48, -5F, -9F, -5F, 10, 3, 10);
            default -> {
                caixa(cabeca, "capuz", 0, 48, -5F, -9F, -4F, 10, 3, 10);
                caixa(tronco, "manto", 0, 32, -5F, 0F, 2F, 10, 18, 1);
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void caixa(PartDefinition pai, String nome, int u, int v,
                              float x, float y, float z, int dx, int dy, int dz) {
        pai.addOrReplaceChild(nome, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, dx, dy, dz),
                PartPose.ZERO);
    }
}
