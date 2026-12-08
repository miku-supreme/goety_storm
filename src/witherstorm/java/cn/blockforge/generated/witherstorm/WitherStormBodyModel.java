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

public final class WitherStormBodyModel extends HierarchicalModel<WitherStormEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "wither_storm_body"), "main");

    private final ModelPart root;
    private final ModelPart top_body_1;
    private final ModelPart top_body_2;
    private final ModelPart top_body_3;
    private final ModelPart top_body_7;
    private final ModelPart top_body_8;
    private final ModelPart top_body_9;
    private final ModelPart main_body;
    private final ModelPart top_body_14;
    private final ModelPart top_body_15;
    private final ModelPart top_body_4;
    private final ModelPart top_body_5;
    private final ModelPart top_body_6;
    private final ModelPart top_body_10;
    private final ModelPart top_body_11;
    private final ModelPart top_body_12;
    private final ModelPart top_body_13;

    public WitherStormBodyModel(ModelPart root) {
        this.root = root;
        this.top_body_1 = root.getChild("top_body_1");
        this.top_body_2 = this.top_body_1.getChild("top_body_2");
        this.top_body_3 = this.top_body_2.getChild("top_body_3");
        this.top_body_7 = root.getChild("top_body_7");
        this.top_body_8 = this.top_body_7.getChild("top_body_8");
        this.top_body_9 = this.top_body_8.getChild("top_body_9");
        this.main_body = root.getChild("main_body");
        this.top_body_14 = root.getChild("top_body_14");
        this.top_body_15 = this.top_body_14.getChild("top_body_15");
        this.top_body_4 = root.getChild("top_body_4");
        this.top_body_5 = this.top_body_4.getChild("top_body_5");
        this.top_body_6 = this.top_body_5.getChild("top_body_6");
        this.top_body_10 = root.getChild("top_body_10");
        this.top_body_11 = this.top_body_10.getChild("top_body_11");
        this.top_body_12 = root.getChild("top_body_12");
        this.top_body_13 = this.top_body_12.getChild("top_body_13");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition top_body_1 = root.addOrReplaceChild("top_body_1", CubeListBuilder.create().texOffs(76, 134).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, 0f, 0f, -0.349066f, 0f, 0f));
        PartDefinition top_body_2 = top_body_1.addOrReplaceChild("top_body_2", CubeListBuilder.create().texOffs(11, 181).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, -0.174533f, 0f, 0f));
        PartDefinition top_body_3 = top_body_2.addOrReplaceChild("top_body_3", CubeListBuilder.create().texOffs(149, 208).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, -0.174533f, 0f, 0f));
        PartDefinition top_body_7 = root.addOrReplaceChild("top_body_7", CubeListBuilder.create().texOffs(154, 121).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(210f, 0f, 8f, -0.349066f, -0.087266f, 0f));
        PartDefinition top_body_8 = top_body_7.addOrReplaceChild("top_body_8", CubeListBuilder.create().texOffs(53, 98).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, -0.174533f, 0f, 0f));
        PartDefinition top_body_9 = top_body_8.addOrReplaceChild("top_body_9", CubeListBuilder.create().texOffs(195, 251).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, -0.174533f, 0f, 0f));
        PartDefinition main_body = root.addOrReplaceChild("main_body", CubeListBuilder.create().texOffs(40, 169).addBox(-64f, -64f, -64f, 128f, 128f, 128f),
                PartPose.offset(0f, 0f, 0f));
        PartDefinition top_body_14 = root.addOrReplaceChild("top_body_14", CubeListBuilder.create().texOffs(63, 200).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -32f, 148f, -0.698132f, 0f, 0f));
        PartDefinition top_body_15 = top_body_14.addOrReplaceChild("top_body_15", CubeListBuilder.create().texOffs(66, 201).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, 0.523599f, 0f, 0f));
        PartDefinition top_body_4 = root.addOrReplaceChild("top_body_4", CubeListBuilder.create().texOffs(52, 106).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(-210f, 0f, 8f, -0.349066f, 0.087266f, 0f));
        PartDefinition top_body_5 = top_body_4.addOrReplaceChild("top_body_5", CubeListBuilder.create().texOffs(20, 42).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, -0.174533f, 0f, 0f));
        PartDefinition top_body_6 = top_body_5.addOrReplaceChild("top_body_6", CubeListBuilder.create().texOffs(207, 99).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, -0.174533f, 0f, 0f));
        PartDefinition top_body_10 = root.addOrReplaceChild("top_body_10", CubeListBuilder.create().texOffs(191, 22).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(-100f, -32f, 64f, -0.698132f, -0.174533f, 0f));
        PartDefinition top_body_11 = top_body_10.addOrReplaceChild("top_body_11", CubeListBuilder.create().texOffs(26, 68).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, 0.349066f, 0f, 0f));
        PartDefinition top_body_12 = root.addOrReplaceChild("top_body_12", CubeListBuilder.create().texOffs(54, 199).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(100f, -32f, 64f, -0.698132f, 0.174533f, 0f));
        PartDefinition top_body_13 = top_body_12.addOrReplaceChild("top_body_13", CubeListBuilder.create().texOffs(63, 231).addBox(-128f, -256f, -128f, 256f, 256f, 256f),
                PartPose.offsetAndRotation(0f, -200f, 0f, 0.349066f, 0f, 0f));
        return LayerDefinition.create(mesh, 1024, 1024);
    }

    @Override
    public void setupAnim(WitherStormEntity storm, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
    }
}
