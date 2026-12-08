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

public final class CommandBlockWitherModel extends HierarchicalModel<CommandBlockWitherEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WitherStormMod.MOD_ID, "command_block_wither"), "main");

    private final ModelPart root;

    final ModelPart mainHead;

    final ModelPart spine;

    private final ModelPart lowerSpine;
    private final ModelPart leftHead;
    private final ModelPart rightHead;

    public CommandBlockWitherModel(ModelPart root) {
        this.root = root;
        this.mainHead = root.getChild("main_head");
        ModelPart supporter = root.getChild("supporter");
        this.spine = supporter.getChild("spine");
        this.lowerSpine = this.spine.getChild("lower_spine");
        this.leftHead = supporter.getChild("left_head");
        this.rightHead = supporter.getChild("right_head");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition supporter = root.addOrReplaceChild("supporter",
                CubeListBuilder.create().texOffs(0, 16).addBox(-10.0F, 3.9F, -0.5F, 20.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        PartDefinition spine = supporter.addOrReplaceChild("spine",
                CubeListBuilder.create().texOffs(0, 22).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(0.0F, 6.9F, -0.5F));

        PartDefinition rib1 = spine.addOrReplaceChild("rib1",
                CubeListBuilder.create().texOffs(24, 22).addBox(-4.0F, 1.5F, 0.5F, 11.0F, 2.0F, 2.0F),
                PartPose.offset(-1.5F, 0.0F, 0.0F));
        rib1.addOrReplaceChild("rib11", CubeListBuilder.create().texOffs(24, 22)
                        .addBox(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 2.5F, 2.5F, 0.0F, 1.5707964F, 0.0F));
        rib1.addOrReplaceChild("rib12", CubeListBuilder.create().texOffs(24, 22)
                        .addBox(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, 2.5F, 2.5F, 0.0F, 1.5707964F, 0.0F));

        PartDefinition rib2 = spine.addOrReplaceChild("rib2",
                CubeListBuilder.create().texOffs(24, 22).addBox(-4.0F, 4.0F, 0.5F, 11.0F, 2.0F, 2.0F),
                PartPose.offset(-1.5F, 0.0F, 0.0F));
        rib2.addOrReplaceChild("rib21", CubeListBuilder.create().texOffs(24, 22)
                        .addBox(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 5.0F, 2.5F, 0.0F, 1.5707964F, 0.0F));
        rib2.addOrReplaceChild("rib22", CubeListBuilder.create().texOffs(24, 22)
                        .addBox(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, 5.0F, 2.5F, 0.0F, 1.5707964F, 0.0F));

        PartDefinition rib3 = spine.addOrReplaceChild("rib3",
                CubeListBuilder.create().texOffs(24, 22).addBox(-4.0F, 6.5F, 0.5F, 11.0F, 2.0F, 2.0F),
                PartPose.offset(-1.5F, 0.0F, 0.0F));
        rib3.addOrReplaceChild("rib31", CubeListBuilder.create().texOffs(24, 22)
                        .addBox(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 7.5F, 2.5F, 0.0F, 1.5707964F, 0.0F));
        rib3.addOrReplaceChild("rib32", CubeListBuilder.create().texOffs(24, 22)
                        .addBox(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, 7.5F, 2.5F, 0.0F, 1.5707964F, 0.0F));

        spine.addOrReplaceChild("lower_spine",
                CubeListBuilder.create().texOffs(12, 22).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        spine.addOrReplaceChild("command_block",
                CubeListBuilder.create().texOffs(32, 48).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 5.0F, -2.0F));

        supporter.addOrReplaceChild("left_head",
                CubeListBuilder.create().texOffs(32, 0).mirror()
                        .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(9.0F, 3.0F, 0.0F));
        supporter.addOrReplaceChild("right_head",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(-9.0F, 3.0F, 0.0F));

        root.addOrReplaceChild("main_head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CommandBlockWitherEntity entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        this.mainHead.yRot = netHeadYaw / 57.295776F;
        this.mainHead.xRot = headPitch / 57.295776F;
        this.mainHead.zRot = 0.0F;
        this.leftHead.zRot = 0.0F;
        this.rightHead.zRot = 0.0F;
        this.spine.xRot = 0.0F;
        this.spine.zRot = 0.0F;
        this.lowerSpine.xRot = 0.0F;
        this.lowerSpine.zRot = 0.0F;

        float sideYaw = (entity.getSmoothedHeadYaw(1) - entity.yBodyRot) / 57.295776F;
        float sidePitch = entity.getSmoothedHeadPitch(1) / 57.295776F;
        this.rightHead.yRot = sideYaw;
        this.rightHead.xRot = sidePitch;
        this.leftHead.yRot = sideYaw;
        this.leftHead.xRot = sidePitch;

        if (entity.getJukeboxToDanceTo() != null) {
            this.mainHead.xRot += Mth.cos(ageInTicks * 1.0F) * 0.5F;
            this.mainHead.zRot += Mth.cos(ageInTicks * 0.5F) * 0.5F;
            this.leftHead.zRot += Mth.cos(ageInTicks * 0.5F - 2.0F) * 0.5F;
            this.rightHead.zRot -= Mth.cos(ageInTicks * 0.5F - 2.0F) * 0.5F;
            this.spine.xRot += Mth.cos(ageInTicks * 0.5F) * 0.5F;
            this.lowerSpine.xRot += Mth.cos(ageInTicks * 0.5F + 1.0F) * 0.5F;
            this.spine.zRot += Mth.cos(ageInTicks * 0.25F) * 0.5F;
            this.lowerSpine.zRot += Mth.cos(ageInTicks * 0.25F + 1.0F) * 0.5F;
        }

        if (entity.isShiftKeyDown()) {
            float wave = Mth.cos(ageInTicks * 0.25F);
            this.spine.xRot += (0.35F + 0.025F * wave) * (float) Math.PI;
            wave = Mth.cos(ageInTicks * 0.25F - 1.5F);
            this.lowerSpine.xRot += (0.35F + 0.05F * wave) * (float) Math.PI;
            wave = Mth.cos(ageInTicks * 0.275F - 1.0F);
            this.leftHead.xRot += (-0.01F + 0.01F * wave) * (float) Math.PI;
            this.rightHead.xRot += (-0.01F + 0.01F * wave) * (float) Math.PI;
        } else {
            float wave = Mth.cos(ageInTicks * 0.1F);
            this.spine.xRot += (0.065F + 0.05F * wave) * (float) Math.PI;
            wave = Mth.cos(ageInTicks * 0.1F - 1.5F);
            this.lowerSpine.xRot += (0.3F + 0.1F * wave) * (float) Math.PI;
            wave = Mth.cos(ageInTicks * 0.125F - 1.0F);
            this.leftHead.xRot += (-0.01F + 0.01F * wave) * (float) Math.PI;
            this.rightHead.xRot += (-0.01F + 0.01F * wave) * (float) Math.PI;
        }
    }
}
