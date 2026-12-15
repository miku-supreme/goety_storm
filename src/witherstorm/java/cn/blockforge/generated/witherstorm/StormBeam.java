package cn.blockforge.generated.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 在头部局部坐标中沿负 Z 轴发出。所有碎块只绘制，不添加世界实体。 */
@Mod.EventBusSubscriber(modid = WitherStormMod.MOD_ID, value = Dist.CLIENT)
public final class StormBeam {
    private static final Matrix4f BASE_INVERSE = new Matrix4f();
    private static int renderingId;

    @SubscribeEvent
    public static void before(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof WitherStormHeadEntity || event.getEntity() instanceof CommandBlockWitherEntity) {
            renderingId = event.getEntity().getId();
            BASE_INVERSE.set(event.getPoseStack().last().pose()).invert();
        }
    }
    private static final class Debris {
        static final BlockState[] ROCKS = {Blocks.DIRT.defaultBlockState(), Blocks.STONE.defaultBlockState(),
                Blocks.COBBLESTONE.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState()};
    }
    private static final int SIDES = 24;
    private static final float[] X = new float[SIDES + 1], Y = new float[SIDES + 1];
    static {
        for (int i = 0; i <= SIDES; ++i) {
            X[i] = Mth.cos(i * Mth.TWO_PI / SIDES);
            Y[i] = Mth.sin(i * Mth.TWO_PI / SIDES);
        }
    }

    static boolean visible(LivingEntity head, Frustum frustum) {
        if (head.isInvisible() || !head.isAlive()) return false;
        Vec3 eye = head.getEyePosition();
        Vec3 forward = Vec3.directionFromRotation(head.getXRot(), head.getYHeadRot());
        return frustum.isVisible(new AABB(eye, eye.add(forward.scale(140))).inflate(17));
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, LivingEntity head, float partial,
            float scale, float reach, float start) {
        Minecraft mc = Minecraft.getInstance();
        // 去掉相机与实体平移，保留骨骼实际旋转和分裂缩放，包括唱片跳舞时的额外转向。
        if (renderingId != head.getId()) return;
        Matrix4f local = new Matrix4f(BASE_INVERSE).mul(pose.last().pose());
        Vector3f startOffset = local.getTranslation(new Vector3f());
        Vector3f axis = local.transformDirection(new Vector3f(0,0,-1));
        if (!axis.isFinite() || !startOffset.isFinite() || axis.lengthSquared()<1e-6f) return;
        Vec3 eye = head.getPosition(partial).add(startOffset.x,startOffset.y,startOffset.z);
        Vec3 dir = new Vec3(axis.x,axis.y,axis.z).normalize();
        Vec3 end = head.level().clip(new ClipContext(eye, eye.add(dir.scale(reach)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, head)).getLocation();
        float length = (float)eye.distanceTo(end) / scale;
        if (length < 0.1f) return;
        double distance = mc.gameRenderer.getMainCamera().getPosition().distanceTo(eye);
        int count = Math.min(StormVisualConfig.DEBRIS.get(), Math.min(distance > 100 ? 5 : 14, (int)(length * scale / 3)));
        float time = (head.tickCount % 12000 + partial) / 120f;
        float seed = (head.getId() & 255) * 0.618034f;
        for (int i = 0; i < count; ++i) {
            float t = Mth.frac(time + seed + i * 0.618034f);
            float z = length * (1 - t * t);
            float radius = (start + z * 0.086f) * (0.27f + 0.49f * Mth.frac(i * 0.41421f));
            float angle = i * 2.4f + seed + t * 4.1f;
            float size = (0.38f + 0.62f * Mth.frac(i * 0.732f)) / scale
                    * Math.min(1, Math.min(t * 7, (1 - t) * 8));
            if (size < 0.01f) continue;
            pose.pushPose();
            pose.translate(radius * Mth.cos(angle), radius * Mth.sin(angle), -z);
            pose.mulPose(Axis.YP.rotation(angle * 2));
            pose.mulPose(Axis.XP.rotation(angle));
            pose.scale(size, size, size);
            pose.translate(-0.5, -0.5, -0.5);
            mc.getBlockRenderer().renderSingleBlock(Debris.ROCKS[i % Debris.ROCKS.length], pose, buffers,
                    0x800080, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        emit(buffers.getBuffer(StormLayers.LIGHT),pose.last().pose(),length,start);
    }

    static void emit(VertexConsumer out, Matrix4f matrix, float length, float start) {
        // 只分层模拟透光，不复制实体，也不改变实际牵引判定。
        for (int shell = 0; shell < 3; shell++) {
            float width = 1f - shell * 0.33f;
            for (int ring = 0; ring < 3; ring++) {
                float a = ring == 0 ? 0 : ring == 1 ? 0.1f : 0.83f;
                float b = ring == 0 ? 0.1f : ring == 1 ? 0.83f : 1;
                for (int i = 0; i < SIDES; ++i) {
                    point(out,matrix,i,a,length,start,width,shell);
                    point(out,matrix,i+1,a,length,start,width,shell);
                    point(out,matrix,i+1,b,length,start,width,shell);
                    point(out,matrix,i,b,length,start,width,shell);
                }
            }
        }
    }

    private static void point(VertexConsumer out, Matrix4f matrix, int i, float t, float length,
            float start, float width, int shell) {
        float z = t * length, r = (start + z * 0.086f) * width;
        int alpha = t == 1 ? 0 : (int)((44 - shell * 7) * (1.4f - t * 0.65f));
        out.vertex(matrix, X[i]*r, Y[i]*r, -z).color(173 + shell*35, 75 + shell*54, 255, alpha)
                .endVertex();
    }
}
