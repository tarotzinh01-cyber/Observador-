package com.observador.client;

import com.observador.WatcherEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Alto, magro e de braços compridos. */
public class ModeloObservador extends HumanoidModel<WatcherEntity> {
    public ModeloObservador(ModelPart root) {
        super(root);
    }

    public static LayerDefinition criar() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition r = mesh.getRoot();
        r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -10F, -4F, 8F, 10F, 8F),
                PartPose.offset(0F, -6F, 0F));
        r.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0F, -6F, 0F));
        PartDefinition tronco = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-3F, 0F, -1.5F, 6F, 14F, 3F), PartPose.offset(0F, -6F, 0F));
        for (int i = 0; i < 4; i++) { // espinhos nas costas
            tronco.addOrReplaceChild("espinho" + i, CubeListBuilder.create().texOffs(0, 40)
                    .addBox(-0.5F, 0F, 0F, 1F, 1F, 4F - i * 0.5F),
                    PartPose.offsetAndRotation(0F, 1F + i * 3F, 1.5F, 0.6F, 0F, 0F));
        }
        for (String lado : new String[] {"right_arm", "left_arm"}) {
            PartDefinition braco = r.addOrReplaceChild(lado, CubeListBuilder.create().texOffs(40, 16)
                    .addBox(-1F, -2F, -1F, 2F, 24F, 2F),
                    PartPose.offset(lado.startsWith("r") ? -4F : 4F, -4F, 0F));
            for (int i = -1; i <= 1; i++) { // garras
                braco.addOrReplaceChild("garra" + (i + 1), CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                        PartPose.offsetAndRotation(i * 0.9F, 21F, 0F, 0F, 0F, -i * 0.2F));
            }
        }
        r.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1F, 0F, -1F, 2F, 16F, 2F),
                PartPose.offset(-2F, 8F, 0F));
        r.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1F, 0F, -1F, 2F, 16F, 2F),
                PartPose.offset(2F, 8F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(WatcherEntity e, float passo, float forca, float idade, float yaw, float pitch) {
        super.setupAnim(e, passo, forca, idade, yaw, pitch);
        head.y = -6F;
        body.y = -6F;
        rightArm.y = -4F;
        leftArm.y = -4F;
        rightArm.x = -4F;
        leftArm.x = 4F;
        rightLeg.y = 8F;
        leftLeg.y = 8F;
        head.zRot = 0.25F; // cabeça torta
        hat.copyFrom(head);
    }
}
