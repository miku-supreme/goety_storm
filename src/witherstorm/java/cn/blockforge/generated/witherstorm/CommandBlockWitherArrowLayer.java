package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Arrow;

public final class CommandBlockWitherArrowLayer
        extends RenderLayer<CommandBlockWitherEntity, CommandBlockWitherModel> {

    private final EntityRenderDispatcher dispatcher;
    private final float scale;

    public CommandBlockWitherArrowLayer(
            LivingEntityRenderer<CommandBlockWitherEntity, CommandBlockWitherModel> renderer,
            EntityRenderDispatcher dispatcher, float scale) {
        super(renderer);
        this.dispatcher = dispatcher;
        this.scale = scale;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int packedLight,
            CommandBlockWitherEntity entity, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int arrows = entity.getArrowCount();
        if (arrows <= 0) {
            return;
        }
        Arrow arrow = new Arrow(entity.level(), entity.getX(), entity.getY(), entity.getZ());
        RandomSource random = RandomSource.create(entity.getId());
        List<ModelPart> parts = this.getParentModel().root().getAllParts()
                .filter(part -> !part.isEmpty())
                .toList();
        if (parts.isEmpty()) {
            return;
        }
        for (int i = 0; i < arrows; i++) {
            pose.pushPose();
            ModelPart part = parts.get(random.nextInt(parts.size()));
            ModelPart.Cube cube = part.getRandomCube(random);
            part.translateAndRotate(pose);
            float f = random.nextFloat();
            float f1 = random.nextFloat();
            float f2 = random.nextFloat();
            float x = Mth.lerp(f, cube.minX, cube.maxX) / 16.0F;
            float y = Mth.lerp(f1, cube.minY, cube.maxY) / 16.0F;
            float z = Mth.lerp(f2, cube.minZ, cube.maxZ) / 16.0F;
            pose.translate(x, y, z);
            pose.scale(this.scale, this.scale, this.scale);
            f = f * 2.0F - 1.0F;
            f1 = f1 * 2.0F - 1.0F;
            f2 = f2 * 2.0F - 1.0F;
            f *= -1.0F;
            f1 *= -1.0F;
            f2 *= -1.0F;
            float f6 = Mth.sqrt(f * f + f2 * f2);
            arrow.setYRot((float) (Mth.atan2(f, f2) * 57.29577951308232D));
            arrow.setXRot((float) (Mth.atan2(f1, f6) * 57.29577951308232D));
            arrow.yRotO = arrow.getYRot();
            arrow.xRotO = arrow.getXRot();
            this.dispatcher.render(arrow, 0.0D, 0.0D, 0.0D, 0.0F, partialTick, pose, buffer, packedLight);
            pose.popPose();
        }
    }
}
