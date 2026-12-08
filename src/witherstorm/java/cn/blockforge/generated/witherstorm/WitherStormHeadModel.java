package cn.blockforge.generated.witherstorm;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class WitherStormHeadModel extends HierarchicalModel<WitherStormHeadEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "wither_storm_head"), "main");

    private final ModelPart root;
    private final ModelPart back_mouth;
    private final ModelPart head;
    private final ModelPart head_left_side;
    private final ModelPart upper_jaw_tooth_5;
    private final ModelPart upper_jaw_tooth_6;
    private final ModelPart upper_jaw_tooth_7;
    private final ModelPart upper_jaw_tooth_8;
    private final ModelPart face;
    private final ModelPart upper_jaw_tooth_1;
    private final ModelPart upper_jaw_tooth_2;
    private final ModelPart upper_jaw_tooth_3;
    private final ModelPart upper_jaw_tooth_4;
    private final ModelPart head_right_side;
    private final ModelPart head_top;
    private final ModelPart upper_jaw_tooth_9;
    private final ModelPart upper_jaw_tooth_10;
    private final ModelPart upper_jaw_tooth_11;
    private final ModelPart upper_jaw_tooth_12;
    private final ModelPart jaw;
    private final ModelPart jaw_front;
    private final ModelPart jaw_left_1;
    private final ModelPart jaw_right_1;
    private final ModelPart jaw_left;
    private final ModelPart bottom_jaw_tooth_9;
    private final ModelPart bottom_jaw_tooth_10;
    private final ModelPart bottom_jaw_tooth_11;
    private final ModelPart bottom_jaw_tooth_12;
    private final ModelPart bottom_jaw_tooth_1;
    private final ModelPart bottom_jaw_tooth_2;
    private final ModelPart bottom_jaw_tooth_3;
    private final ModelPart bottom_jaw_tooth_4;
    private final ModelPart jaw_right;
    private final ModelPart bottom_jaw_tooth_5;
    private final ModelPart bottom_jaw_tooth_6;
    private final ModelPart bottom_jaw_tooth_7;
    private final ModelPart bottom_jaw_tooth_8;

    public WitherStormHeadModel(ModelPart root) {
        this.root = root;
        this.back_mouth = root.getChild("back_mouth");
        this.head = this.back_mouth.getChild("head");
        this.head_left_side = this.head.getChild("head_left_side");
        this.upper_jaw_tooth_5 = this.head.getChild("upper_jaw_tooth_5");
        this.upper_jaw_tooth_6 = this.upper_jaw_tooth_5.getChild("upper_jaw_tooth_6");
        this.upper_jaw_tooth_7 = this.upper_jaw_tooth_6.getChild("upper_jaw_tooth_7");
        this.upper_jaw_tooth_8 = this.upper_jaw_tooth_7.getChild("upper_jaw_tooth_8");
        this.face = this.head.getChild("face");
        this.upper_jaw_tooth_1 = this.head.getChild("upper_jaw_tooth_1");
        this.upper_jaw_tooth_2 = this.upper_jaw_tooth_1.getChild("upper_jaw_tooth_2");
        this.upper_jaw_tooth_3 = this.upper_jaw_tooth_2.getChild("upper_jaw_tooth_3");
        this.upper_jaw_tooth_4 = this.upper_jaw_tooth_3.getChild("upper_jaw_tooth_4");
        this.head_right_side = this.head.getChild("head_right_side");
        this.head_top = this.head.getChild("head_top");
        this.upper_jaw_tooth_9 = this.head.getChild("upper_jaw_tooth_9");
        this.upper_jaw_tooth_10 = this.upper_jaw_tooth_9.getChild("upper_jaw_tooth_10");
        this.upper_jaw_tooth_11 = this.upper_jaw_tooth_10.getChild("upper_jaw_tooth_11");
        this.upper_jaw_tooth_12 = this.upper_jaw_tooth_11.getChild("upper_jaw_tooth_12");
        this.jaw = this.back_mouth.getChild("jaw");
        this.jaw_front = this.jaw.getChild("jaw_front");
        this.jaw_left_1 = this.jaw_front.getChild("jaw_left_1");
        this.jaw_right_1 = this.jaw_front.getChild("jaw_right_1");
        this.jaw_left = this.jaw.getChild("jaw_left");
        this.bottom_jaw_tooth_9 = this.jaw.getChild("bottom_jaw_tooth_9");
        this.bottom_jaw_tooth_10 = this.bottom_jaw_tooth_9.getChild("bottom_jaw_tooth_10");
        this.bottom_jaw_tooth_11 = this.bottom_jaw_tooth_10.getChild("bottom_jaw_tooth_11");
        this.bottom_jaw_tooth_12 = this.bottom_jaw_tooth_11.getChild("bottom_jaw_tooth_12");
        this.bottom_jaw_tooth_1 = this.jaw.getChild("bottom_jaw_tooth_1");
        this.bottom_jaw_tooth_2 = this.bottom_jaw_tooth_1.getChild("bottom_jaw_tooth_2");
        this.bottom_jaw_tooth_3 = this.bottom_jaw_tooth_2.getChild("bottom_jaw_tooth_3");
        this.bottom_jaw_tooth_4 = this.bottom_jaw_tooth_3.getChild("bottom_jaw_tooth_4");
        this.jaw_right = this.jaw.getChild("jaw_right");
        this.bottom_jaw_tooth_5 = this.jaw.getChild("bottom_jaw_tooth_5");
        this.bottom_jaw_tooth_6 = this.bottom_jaw_tooth_5.getChild("bottom_jaw_tooth_6");
        this.bottom_jaw_tooth_7 = this.bottom_jaw_tooth_6.getChild("bottom_jaw_tooth_7");
        this.bottom_jaw_tooth_8 = this.bottom_jaw_tooth_7.getChild("bottom_jaw_tooth_8");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition back_mouth = root.addOrReplaceChild("back_mouth", CubeListBuilder.create().texOffs(0, 0).addBox(-28f, -28f, -8f, 56f, 54f, 8f),
                PartPose.offset(0f, 0f, -18f));
        PartDefinition head = back_mouth.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-20f, -28f, -40f, 40f, 32f, 48f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition head_left_side = head.addOrReplaceChild("head_left_side", CubeListBuilder.create().texOffs(0, 0).addBox(20f, -28f, -40f, 8f, 32f, 48f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition upper_jaw_tooth_5 = head.addOrReplaceChild("upper_jaw_tooth_5", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(24f, 4f, 0f));
        PartDefinition upper_jaw_tooth_6 = upper_jaw_tooth_5.addOrReplaceChild("upper_jaw_tooth_6", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition upper_jaw_tooth_7 = upper_jaw_tooth_6.addOrReplaceChild("upper_jaw_tooth_7", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition upper_jaw_tooth_8 = upper_jaw_tooth_7.addOrReplaceChild("upper_jaw_tooth_8", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition face = head.addOrReplaceChild("face", CubeListBuilder.create().texOffs(0, 96).addBox(-20f, -28f, -48f, 40f, 32f, 8f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition upper_jaw_tooth_1 = head.addOrReplaceChild("upper_jaw_tooth_1", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(-24f, 4f, 0f));
        PartDefinition upper_jaw_tooth_2 = upper_jaw_tooth_1.addOrReplaceChild("upper_jaw_tooth_2", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition upper_jaw_tooth_3 = upper_jaw_tooth_2.addOrReplaceChild("upper_jaw_tooth_3", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition upper_jaw_tooth_4 = upper_jaw_tooth_3.addOrReplaceChild("upper_jaw_tooth_4", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition head_right_side = head.addOrReplaceChild("head_right_side", CubeListBuilder.create().texOffs(0, 0).addBox(-28f, -28f, -40f, 8f, 32f, 48f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition head_top = head.addOrReplaceChild("head_top", CubeListBuilder.create().texOffs(0, 0).addBox(-20f, -36f, -40f, 40f, 8f, 48f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition upper_jaw_tooth_9 = head.addOrReplaceChild("upper_jaw_tooth_9", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(16f, 4f, -44f));
        PartDefinition upper_jaw_tooth_10 = upper_jaw_tooth_9.addOrReplaceChild("upper_jaw_tooth_10", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(-10f, 0f, 0f));
        PartDefinition upper_jaw_tooth_11 = upper_jaw_tooth_10.addOrReplaceChild("upper_jaw_tooth_11", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(-10f, 0f, 0f));
        PartDefinition upper_jaw_tooth_12 = upper_jaw_tooth_11.addOrReplaceChild("upper_jaw_tooth_12", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, 0f, -2f, 4f, 4f, 4f),
                PartPose.offset(-10f, 0f, 0f));
        PartDefinition jaw = back_mouth.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 0).addBox(-20f, 0f, -48f, 40f, 12f, 48f),
                PartPose.offset(0f, 14f, -4f));
        PartDefinition jaw_front = jaw.addOrReplaceChild("jaw_front", CubeListBuilder.create().texOffs(0, 0).addBox(-20f, 0f, -56f, 40f, 12f, 8f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition jaw_left_1 = jaw_front.addOrReplaceChild("jaw_left_1", CubeListBuilder.create().texOffs(0, 0).addBox(20f, 0f, -48f, 8f, 12f, 48f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition jaw_right_1 = jaw_front.addOrReplaceChild("jaw_right_1", CubeListBuilder.create().texOffs(0, 0).addBox(-28f, 0f, -48f, 8f, 12f, 48f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition jaw_left = jaw.addOrReplaceChild("jaw_left", CubeListBuilder.create().texOffs(0, 0).addBox(20f, 0f, -48f, 8f, 12f, 48f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition bottom_jaw_tooth_9 = jaw.addOrReplaceChild("bottom_jaw_tooth_9", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(16f, 0f, -52f));
        PartDefinition bottom_jaw_tooth_10 = bottom_jaw_tooth_9.addOrReplaceChild("bottom_jaw_tooth_10", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(-10f, 0f, 0f));
        PartDefinition bottom_jaw_tooth_11 = bottom_jaw_tooth_10.addOrReplaceChild("bottom_jaw_tooth_11", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(-10f, 0f, 0f));
        PartDefinition bottom_jaw_tooth_12 = bottom_jaw_tooth_11.addOrReplaceChild("bottom_jaw_tooth_12", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(-10f, 0f, 0f));
        PartDefinition bottom_jaw_tooth_1 = jaw.addOrReplaceChild("bottom_jaw_tooth_1", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(-24f, 0f, -8f));
        PartDefinition bottom_jaw_tooth_2 = bottom_jaw_tooth_1.addOrReplaceChild("bottom_jaw_tooth_2", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition bottom_jaw_tooth_3 = bottom_jaw_tooth_2.addOrReplaceChild("bottom_jaw_tooth_3", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition bottom_jaw_tooth_4 = bottom_jaw_tooth_3.addOrReplaceChild("bottom_jaw_tooth_4", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition jaw_right = jaw.addOrReplaceChild("jaw_right", CubeListBuilder.create().texOffs(0, 0).addBox(-28f, 0f, -48f, 8f, 12f, 48f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition bottom_jaw_tooth_5 = jaw.addOrReplaceChild("bottom_jaw_tooth_5", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(24f, 0f, -8f));
        PartDefinition bottom_jaw_tooth_6 = bottom_jaw_tooth_5.addOrReplaceChild("bottom_jaw_tooth_6", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition bottom_jaw_tooth_7 = bottom_jaw_tooth_6.addOrReplaceChild("bottom_jaw_tooth_7", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        PartDefinition bottom_jaw_tooth_8 = bottom_jaw_tooth_7.addOrReplaceChild("bottom_jaw_tooth_8", CubeListBuilder.create().texOffs(0, 88).addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, 0f, -12f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(WitherStormHeadEntity storm, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        this.back_mouth.yRot = netHeadYaw / 57.295776F;
        this.back_mouth.xRot = headPitch / 57.295776F;
        this.back_mouth.zRot = 0.0F;
        if (storm.getJukeboxToDanceTo() != null) {
            this.back_mouth.xRot += Mth.cos(ageInTicks * 0.5F) * 0.5F;
            this.back_mouth.zRot += Mth.cos(ageInTicks * 0.25F) * 0.5F;
        }
        this.jaw.xRot = storm.openMouthCounter > 0 ? 0.5F : 0.0F;
    }
}
