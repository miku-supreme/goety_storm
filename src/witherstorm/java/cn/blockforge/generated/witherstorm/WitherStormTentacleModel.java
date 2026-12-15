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

public final class WitherStormTentacleModel extends HierarchicalModel<WitherStormTentacleEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "wither_storm_tentacle"), "main");

    private final ModelPart root;
    private final ModelPart tentecle_block;
    private final ModelPart tentecle_base_1;
    private final ModelPart tentecle_base_2;
    private final ModelPart tentecle_base_3;
    private final ModelPart tentecle_base_4;
    private final ModelPart tentecle_middle_1;
    private final ModelPart tentecle_middle_2;
    private final ModelPart tentecle_middle_3;
    private final ModelPart tentecle_tip_1;
    private final ModelPart tentecle_tip_2;
    private final ModelPart tentecle_tip_3;

    private final StormTentacleMotion motion;

    public WitherStormTentacleModel(ModelPart root) {
        this.motion = new StormTentacleMotion(root, false);
        this.root = root;
        this.tentecle_block = root.getChild("tentecle_block");
        this.tentecle_base_1 = this.tentecle_block.getChild("tentecle_base_1");
        this.tentecle_base_2 = this.tentecle_base_1.getChild("tentecle_base_2");
        this.tentecle_base_3 = this.tentecle_base_2.getChild("tentecle_base_3");
        this.tentecle_base_4 = this.tentecle_base_3.getChild("tentecle_base_4");
        this.tentecle_middle_1 = this.tentecle_base_4.getChild("tentecle_middle_1");
        this.tentecle_middle_2 = this.tentecle_middle_1.getChild("tentecle_middle_2");
        this.tentecle_middle_3 = this.tentecle_middle_2.getChild("tentecle_middle_3");
        this.tentecle_tip_1 = this.tentecle_middle_3.getChild("tentecle_tip_1");
        this.tentecle_tip_2 = this.tentecle_tip_1.getChild("tentecle_tip_2");
        this.tentecle_tip_3 = this.tentecle_tip_2.getChild("tentecle_tip_3");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition tentecle_block = root.addOrReplaceChild("tentecle_block", CubeListBuilder.create().texOffs(0, 0).addBox(-32f, 0f, -32f, 64f, 64f, 64f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition tentecle_base_1 = tentecle_block.addOrReplaceChild("tentecle_base_1", CubeListBuilder.create().texOffs(0, 0).addBox(-16f, -128f, -16f, 32f, 128f, 32f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition tentecle_base_2 = tentecle_base_1.addOrReplaceChild("tentecle_base_2", CubeListBuilder.create().texOffs(0, 0).addBox(-24f, -64f, -24f, 48f, 64f, 48f),
                PartPose.offset(0f, -128f, 0f));
        PartDefinition tentecle_base_3 = tentecle_base_2.addOrReplaceChild("tentecle_base_3", CubeListBuilder.create().texOffs(0, 0).addBox(-22f, -64f, -22f, 44f, 64f, 44f),
                PartPose.offset(0f, -64f, 0f));
        PartDefinition tentecle_base_4 = tentecle_base_3.addOrReplaceChild("tentecle_base_4", CubeListBuilder.create().texOffs(0, 0).addBox(-20f, -96f, -20f, 40f, 96f, 40f),
                PartPose.offset(0f, -64f, 0f));
        PartDefinition tentecle_middle_1 = tentecle_base_4.addOrReplaceChild("tentecle_middle_1", CubeListBuilder.create().texOffs(0, 0).addBox(-18f, -64f, -18f, 36f, 64f, 36f),
                PartPose.offset(0f, -96f, 0f));
        PartDefinition tentecle_middle_2 = tentecle_middle_1.addOrReplaceChild("tentecle_middle_2", CubeListBuilder.create().texOffs(0, 0).addBox(-16f, -128f, -16f, 32f, 128f, 32f),
                PartPose.offset(0f, -64f, 0f));
        PartDefinition tentecle_middle_3 = tentecle_middle_2.addOrReplaceChild("tentecle_middle_3", CubeListBuilder.create().texOffs(0, 0).addBox(-14f, -148f, -14f, 28f, 148f, 28f),
                PartPose.offset(0f, -128f, 0f));
        PartDefinition tentecle_tip_1 = tentecle_middle_3.addOrReplaceChild("tentecle_tip_1", CubeListBuilder.create().texOffs(0, 0).addBox(-10f, -164f, -10f, 20f, 164f, 20f),
                PartPose.offset(0f, -148f, 0f));
        PartDefinition tentecle_tip_2 = tentecle_tip_1.addOrReplaceChild("tentecle_tip_2", CubeListBuilder.create().texOffs(0, 0).addBox(-8f, -128f, -8f, 16f, 128f, 16f),
                PartPose.offset(0f, -164f, 0f));
        PartDefinition tentecle_tip_3 = tentecle_tip_2.addOrReplaceChild("tentecle_tip_3", CubeListBuilder.create().texOffs(0, 0).addBox(-8f, -128f, -8f, 16f, 128f, 16f),
                PartPose.offset(0f, -128f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(WitherStormTentacleEntity storm, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        if (storm.getJukeboxToDanceTo() == null) {
            motion.apply(storm.getId(), storm.level().getGameTime() + (double)(ageInTicks-storm.tickCount));
            return;
        }
        this.tentecle_block.xRot = 1.575F;
        this.tentecle_base_1.yRot = (0.45F * Mth.sin(ageInTicks * 0.031200068F + 3.9F));
        this.tentecle_base_1.zRot = (0.5F * Mth.sin(ageInTicks * 0.04F + 3.9F));
        this.tentecle_base_2.zRot = (0.2F * Mth.sin(ageInTicks * 0.04F + 3.6F));
        this.tentecle_base_3.zRot = (0.2F * Mth.sin(ageInTicks * 0.04F + 3.3F));
        this.tentecle_base_4.zRot = (0.2F * Mth.sin(ageInTicks * 0.04F + 3.0F));
        this.tentecle_middle_1.zRot = (0.15F * Mth.sin(ageInTicks * 0.04F + 2.8F));
        this.tentecle_middle_2.zRot = (0.15F * Mth.sin(ageInTicks * 0.04F + 2.4F));
        this.tentecle_middle_3.zRot = (0.15F * Mth.sin(ageInTicks * 0.04F + 2.0F));
        this.tentecle_tip_1.zRot = (0.1F * Mth.sin(ageInTicks * 0.04F + 1.8F));
        this.tentecle_tip_2.zRot = (0.1F * Mth.sin(ageInTicks * 0.04F + 1.4F));
        this.tentecle_tip_3.zRot = (0.2F * Mth.sin(ageInTicks * 0.04F + 1.0F));
        this.tentecle_base_1.xRot = (0.5F * Mth.sin(ageInTicks * 0.075F + 3.9F));
        this.tentecle_base_2.xRot = (0.3F * Mth.sin(ageInTicks * 0.075F + 3.6F));
        this.tentecle_base_3.xRot = (0.2F * Mth.sin(ageInTicks * 0.075F + 3.3F));
        this.tentecle_base_4.xRot = (0.2F * Mth.sin(ageInTicks * 0.075F + 3.0F));
        this.tentecle_middle_1.xRot = (0.2F * Mth.sin(ageInTicks * 0.075F + 2.8F));
        this.tentecle_middle_2.xRot = (0.2F * Mth.sin(ageInTicks * 0.075F + 2.4F));
        this.tentecle_middle_3.xRot = (0.2F * Mth.sin(ageInTicks * 0.075F + 2.0F));
        this.tentecle_tip_1.xRot = (0.1F * Mth.sin(ageInTicks * 0.075F + 1.8F));
        this.tentecle_tip_2.xRot = (0.1F * Mth.sin(ageInTicks * 0.075F + 1.4F));
        this.tentecle_tip_3.xRot = (0.2F * Mth.sin(ageInTicks * 0.075F + 1.0F));
        if (storm.getJukeboxToDanceTo() != null) {
            this.tentecle_base_1.zRot = (Mth.sin(ageInTicks * 0.5F) * 0.25F);
            this.tentecle_base_1.xRot = (0.45F * Mth.sin(ageInTicks * 0.25F + 3.9F));
            this.tentecle_base_2.xRot = (0.3F * Mth.sin(ageInTicks * 0.25F + 3.6F));
            this.tentecle_base_3.xRot = (0.2F * Mth.sin(ageInTicks * 0.25F + 3.3F));
            this.tentecle_base_4.xRot = (0.2F * Mth.sin(ageInTicks * 0.25F + 3.0F));
            this.tentecle_middle_1.xRot = (0.2F * Mth.sin(ageInTicks * 0.25F + 2.8F));
            this.tentecle_middle_2.xRot = (0.2F * Mth.sin(ageInTicks * 0.25F + 2.4F));
            this.tentecle_middle_3.xRot = (0.2F * Mth.sin(ageInTicks * 0.25F + 2.0F));
            this.tentecle_tip_1.xRot = (0.1F * Mth.sin(ageInTicks * 0.25F + 1.8F));
            this.tentecle_tip_2.xRot = (0.1F * Mth.sin(ageInTicks * 0.25F + 1.4F));
            this.tentecle_tip_3.xRot = (0.2F * Mth.sin(ageInTicks * 0.25F + 1.0F));
        }
    }
}
