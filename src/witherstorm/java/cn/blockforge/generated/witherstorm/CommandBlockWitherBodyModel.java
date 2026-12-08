package cn.blockforge.generated.witherstorm;

import java.util.Random;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public final class CommandBlockWitherBodyModel extends HierarchicalModel<WitherStormEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "command_block_wither_body"), "main");

    private final ModelPart root;

    public CommandBlockWitherBodyModel(ModelPart root) {
        this.root = root;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        Random random = new Random(1660L);

        root.addOrReplaceChild("Body3",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(0.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body8",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(4.0F, 2.0F, 0.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body9",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(6.0F, 2.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body7",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(-4.0F, -7.0F, -2.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body10",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(-4.0F, 8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body6",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(2.0F, 4.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body5",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(-10.0F, 4.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body4",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(-8.0F, -2.0F, 0.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body1",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(-2.0F, 0.0F, -2.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("Body2",
                CubeListBuilder.create().texOffs(random.nextInt(16), random.nextInt(16))
                        .addBox(-12.0F, 1.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(WitherStormEntity storm, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
    }
}
