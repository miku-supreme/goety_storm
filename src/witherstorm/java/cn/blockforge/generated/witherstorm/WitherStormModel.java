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

public final class WitherStormModel extends HierarchicalModel<WitherStormEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "wither_storm"), "main");

    private final ModelPart root;
    private final ModelPart body_7;
    private final ModelPart body_top_13;
    private final ModelPart body_top_17;
    private final ModelPart body_top_18;
    private final ModelPart body_top_15;
    private final ModelPart body_top_16;
    private final ModelPart body_top_14;
    private final ModelPart body_left_1;
    private final ModelPart body_left_2;
    private final ModelPart command_block;
    private final ModelPart body_1;
    private final ModelPart body_6;
    private final ModelPart body_4;
    private final ModelPart body_5;
    private final ModelPart body_right_3;
    private final ModelPart body_right_4;
    private final ModelPart body_9;
    private final ModelPart body_10;
    private final ModelPart body_top_1;
    private final ModelPart body_top_3;
    private final ModelPart body_top_4;
    private final ModelPart body_top_5;
    private final ModelPart body_top_6;
    private final ModelPart body_top_2;
    private final ModelPart cavity;
    private final ModelPart body_3;
    private final ModelPart body_right_1;
    private final ModelPart body_right_2;
    private final ModelPart body_12;
    private final ModelPart bottom_2;
    private final ModelPart body_11;
    private final ModelPart body_left_5;
    private final ModelPart body_left_6;
    private final ModelPart bottom_1;
    private final ModelPart body_2;
    private final ModelPart body_left_3;
    private final ModelPart body_left_4;
    private final ModelPart bottom_3;
    private final ModelPart body_top_7;
    private final ModelPart body_top_8;
    private final ModelPart body_top_9;
    private final ModelPart body_top_10;
    private final ModelPart body_top_11;
    private final ModelPart body_top_12;
    private final ModelPart body_right_5;
    private final ModelPart body_right_6;

    public WitherStormModel(ModelPart root) {
        this.root = root;
        this.body_7 = root.getChild("body_7");
        this.body_top_13 = root.getChild("body_top_13");
        this.body_top_17 = this.body_top_13.getChild("body_top_17");
        this.body_top_18 = this.body_top_17.getChild("body_top_18");
        this.body_top_15 = this.body_top_13.getChild("body_top_15");
        this.body_top_16 = this.body_top_15.getChild("body_top_16");
        this.body_top_14 = this.body_top_13.getChild("body_top_14");
        this.body_left_1 = root.getChild("body_left_1");
        this.body_left_2 = this.body_left_1.getChild("body_left_2");
        this.command_block = root.getChild("command_block");
        this.body_1 = root.getChild("body_1");
        this.body_6 = root.getChild("body_6");
        this.body_4 = root.getChild("body_4");
        this.body_5 = root.getChild("body_5");
        this.body_right_3 = root.getChild("body_right_3");
        this.body_right_4 = this.body_right_3.getChild("body_right_4");
        this.body_9 = root.getChild("body_9");
        this.body_10 = root.getChild("body_10");
        this.body_top_1 = root.getChild("body_top_1");
        this.body_top_3 = this.body_top_1.getChild("body_top_3");
        this.body_top_4 = this.body_top_3.getChild("body_top_4");
        this.body_top_5 = this.body_top_1.getChild("body_top_5");
        this.body_top_6 = this.body_top_5.getChild("body_top_6");
        this.body_top_2 = this.body_top_1.getChild("body_top_2");
        this.cavity = root.getChild("cavity");
        this.body_3 = root.getChild("body_3");
        this.body_right_1 = root.getChild("body_right_1");
        this.body_right_2 = this.body_right_1.getChild("body_right_2");
        this.body_12 = root.getChild("body_12");
        this.bottom_2 = root.getChild("bottom_2");
        this.body_11 = root.getChild("body_11");
        this.body_left_5 = root.getChild("body_left_5");
        this.body_left_6 = this.body_left_5.getChild("body_left_6");
        this.bottom_1 = root.getChild("bottom_1");
        this.body_2 = root.getChild("body_2");
        this.body_left_3 = root.getChild("body_left_3");
        this.body_left_4 = this.body_left_3.getChild("body_left_4");
        this.bottom_3 = root.getChild("bottom_3");
        this.body_top_7 = root.getChild("body_top_7");
        this.body_top_8 = this.body_top_7.getChild("body_top_8");
        this.body_top_9 = this.body_top_7.getChild("body_top_9");
        this.body_top_10 = this.body_top_9.getChild("body_top_10");
        this.body_top_11 = this.body_top_7.getChild("body_top_11");
        this.body_top_12 = this.body_top_11.getChild("body_top_12");
        this.body_right_5 = root.getChild("body_right_5");
        this.body_right_6 = this.body_right_5.getChild("body_right_6");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body_7 = root.addOrReplaceChild("body_7", CubeListBuilder.create().texOffs(0, 128).addBox(-32f, -100f, 0f, 64f, 256f, 64f),
                PartPose.offset(-24f, 0f, 32f));
        PartDefinition body_top_13 = root.addOrReplaceChild("body_top_13", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(0f, -128f, -32f, 0.698132f, 0f, 0f));
        PartDefinition body_top_17 = body_top_13.addOrReplaceChild("body_top_17", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(-48f, -44f, 0f, 0f, 0f, -0.523599f));
        PartDefinition body_top_18 = body_top_17.addOrReplaceChild("body_top_18", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_top_15 = body_top_13.addOrReplaceChild("body_top_15", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(48f, -44f, 0f, 0f, 0f, 0.523599f));
        PartDefinition body_top_16 = body_top_15.addOrReplaceChild("body_top_16", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_top_14 = body_top_13.addOrReplaceChild("body_top_14", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_left_1 = root.addOrReplaceChild("body_left_1", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(100f, -128f, 0f, 0f, 0f, 1.047198f));
        PartDefinition body_left_2 = body_left_1.addOrReplaceChild("body_left_2", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition command_block = root.addOrReplaceChild("command_block", CubeListBuilder.create().texOffs(0, 0).addBox(-8f, -8f, -8f, 16f, 16f, 16f),
                PartPose.offsetAndRotation(0f, 16f, 0f, 0f, 0f, 0.001745f));
        PartDefinition body_1 = root.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(0, 128).addBox(-64f, -100f, -32f, 64f, 200f, 64f),
                PartPose.offset(-24f, 0f, 0f));
        PartDefinition body_6 = root.addOrReplaceChild("body_6", CubeListBuilder.create().texOffs(0, 128).addBox(16f, -100f, 16f, 64f, 256f, 64f),
                PartPose.offset(-16f, 0f, 8f));
        PartDefinition body_4 = root.addOrReplaceChild("body_4", CubeListBuilder.create().texOffs(0, 128).addBox(-32f, -100f, -32f, 64f, 200f, 64f),
                PartPose.offset(0f, 124f, 0f));
        PartDefinition body_5 = root.addOrReplaceChild("body_5", CubeListBuilder.create().texOffs(256, 0).addBox(-24f, -100f, -24f, 48f, 256f, 48f),
                PartPose.offset(-32f, 200f, -32f));
        PartDefinition body_right_3 = root.addOrReplaceChild("body_right_3", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(-196f, -164f, 0f, 0f, 0f, -1.308997f));
        PartDefinition body_right_4 = body_right_3.addOrReplaceChild("body_right_4", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_9 = root.addOrReplaceChild("body_9", CubeListBuilder.create().texOffs(0, 128).addBox(0f, -64f, 0f, 64f, 256f, 64f),
                PartPose.offset(24f, 0f, -8f));
        PartDefinition body_10 = root.addOrReplaceChild("body_10", CubeListBuilder.create().texOffs(256, 0).addBox(-24f, -100f, -24f, 48f, 256f, 48f),
                PartPose.offset(32f, 200f, 32f));
        PartDefinition body_top_1 = root.addOrReplaceChild("body_top_1", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -84f, 0f));
        PartDefinition body_top_3 = body_top_1.addOrReplaceChild("body_top_3", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(48f, -44f, 0f, 0f, 0f, 0.523599f));
        PartDefinition body_top_4 = body_top_3.addOrReplaceChild("body_top_4", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_top_5 = body_top_1.addOrReplaceChild("body_top_5", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(-48f, -44f, 0f, 0f, 0f, -0.523599f));
        PartDefinition body_top_6 = body_top_5.addOrReplaceChild("body_top_6", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_top_2 = body_top_1.addOrReplaceChild("body_top_2", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition cavity = root.addOrReplaceChild("cavity", CubeListBuilder.create().texOffs(0, 0).addBox(-32f, -32f, -32f, 64f, 64f, 64f),
                PartPose.offset(0f, -8f, 0f));
        PartDefinition body_3 = root.addOrReplaceChild("body_3", CubeListBuilder.create().texOffs(0, 128).addBox(-64f, -100f, -64f, 64f, 240f, 64f),
                PartPose.offset(0f, 0f, -32f));
        PartDefinition body_right_1 = root.addOrReplaceChild("body_right_1", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(-100f, -128f, 0f, 0f, 0f, -0.872665f));
        PartDefinition body_right_2 = body_right_1.addOrReplaceChild("body_right_2", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_12 = root.addOrReplaceChild("body_12", CubeListBuilder.create().texOffs(0, 128).addBox(0f, 0f, -64f, 64f, 240f, 64f),
                PartPose.offset(48f, -24f, 0f));
        PartDefinition bottom_2 = root.addOrReplaceChild("bottom_2", CubeListBuilder.create().texOffs(256, 0).addBox(-32f, 148f, -32f, 32f, 128f, 32f),
                PartPose.offset(0f, 200f, 0f));
        PartDefinition body_11 = root.addOrReplaceChild("body_11", CubeListBuilder.create().texOffs(0, 128).addBox(-64f, 0f, -64f, 64f, 240f, 64f),
                PartPose.offset(48f, -24f, -32f));
        PartDefinition body_left_5 = root.addOrReplaceChild("body_left_5", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(196f, -164f, 0f, 0f, 0f, 0.523599f));
        PartDefinition body_left_6 = body_left_5.addOrReplaceChild("body_left_6", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition bottom_1 = root.addOrReplaceChild("bottom_1", CubeListBuilder.create().texOffs(256, 0).addBox(-24f, -100f, -24f, 48f, 256f, 48f),
                PartPose.offset(0f, 250f, 0f));
        PartDefinition body_2 = root.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(0, 128).addBox(-32f, -100f, 0f, 64f, 256f, 64f),
                PartPose.offset(-24f, 0f, 32f));
        PartDefinition body_left_3 = root.addOrReplaceChild("body_left_3", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(196f, -164f, 0f, 0f, 0f, 1.308997f));
        PartDefinition body_left_4 = body_left_3.addOrReplaceChild("body_left_4", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition bottom_3 = root.addOrReplaceChild("bottom_3", CubeListBuilder.create().texOffs(256, 0).addBox(0f, 96f, 0f, 32f, 256f, 32f),
                PartPose.offset(0f, 200f, 0f));
        PartDefinition body_top_7 = root.addOrReplaceChild("body_top_7", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(0f, -128f, 32f, -0.698132f, 0f, 0f));
        PartDefinition body_top_8 = body_top_7.addOrReplaceChild("body_top_8", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_top_9 = body_top_7.addOrReplaceChild("body_top_9", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(48f, -44f, 0f, 0f, 0f, 0.523599f));
        PartDefinition body_top_10 = body_top_9.addOrReplaceChild("body_top_10", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_top_11 = body_top_7.addOrReplaceChild("body_top_11", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(-48f, -44f, 0f, 0f, 0f, -0.523599f));
        PartDefinition body_top_12 = body_top_11.addOrReplaceChild("body_top_12", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        PartDefinition body_right_5 = root.addOrReplaceChild("body_right_5", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offsetAndRotation(-196f, -164f, 0f, 0f, 0f, -0.523599f));
        PartDefinition body_right_6 = body_right_5.addOrReplaceChild("body_right_6", CubeListBuilder.create().texOffs(0, 0).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, -112f, 0f));
        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override
    public void setupAnim(WitherStormEntity storm, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.visible = true;
        this.command_block.visible = !storm.doesntContainACommandBlock();
    }
}
