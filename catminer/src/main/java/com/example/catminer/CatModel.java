package com.example.catminer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Кот, вцепившийся в блок и царапающий его лапами. */
public class CatModel extends Model {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(CatMiner.MODID, "cat"), "main");

    private final ModelPart root, body, head, armL, armR, legL, legR, tail;

    public CatModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.armL = root.getChild("arm_l");
        this.armR = root.getChild("arm_r");
        this.legL = root.getChild("leg_l");
        this.legR = root.getChild("leg_r");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();

        p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(20, 0)
                .addBox(-3, -10, -2, 6, 10, 4), PartPose.offset(0, 17, 0));

        PartDefinition head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.5f, -4, -2.5f, 5, 4, 5), PartPose.offset(0, 8, 0));
        head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(0, 10)
                .addBox(-1, -2, -0.5f, 2, 2, 1), PartPose.offset(1.5f, -4, 0));
        head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(8, 10)
                .addBox(-1, -2, -0.5f, 2, 2, 1), PartPose.offset(-1.5f, -4, 0));

        p.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(40, 0)
                .addBox(-1, 0, -1, 2, 7, 2), PartPose.offset(4, 8, 0));
        p.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(48, 0)
                .addBox(-1, 0, -1, 2, 7, 2), PartPose.offset(-4, 8, 0));
        p.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(40, 10)
                .addBox(-1, 0, -1, 2, 7, 2), PartPose.offset(1.5f, 17, 0));
        p.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(48, 10)
                .addBox(-1, 0, -1, 2, 7, 2), PartPose.offset(-1.5f, 17, 0));
        p.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-1, -1, 0, 2, 2, 8), PartPose.offset(0, 16, 2));

        return LayerDefinition.create(mesh, 64, 32);
    }

    /** Анимация царапанья: лапы поочерёдно взмахивают, хвост виляет. */
    public void animate(float t) {
        float s = Mth.sin(t * 0.9f);
        body.xRot = -0.15f;
        head.xRot = -0.35f + Mth.sin(t * 0.9f + 1.0f) * 0.08f;
        armL.xRot = -2.0f + s * 0.6f;
        armR.xRot = -2.0f - s * 0.6f;
        armL.zRot = -0.25f;
        armR.zRot = 0.25f;
        legL.xRot = -0.5f - s * 0.25f;
        legR.xRot = -0.5f + s * 0.25f;
        tail.xRot = -0.6f;
        tail.yRot = Mth.sin(t * 0.35f) * 0.5f;
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay,
                               float r, float g, float b, float a) {
        root.render(ps, vc, light, overlay, r, g, b, a);
    }
}
