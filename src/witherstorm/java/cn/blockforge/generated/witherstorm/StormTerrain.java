package cn.blockforge.generated.witherstorm;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** 随视觉跟踪对象释放；不持有世界、区块或部件。 */
final class StormTerrain {
    private static final Direction[] SIDES={Direction.EAST,Direction.WEST,Direction.UP,Direction.DOWN,Direction.SOUTH,Direction.NORTH};
    private static final int COLUMNS=16;
    private record Sample(BlockState state,BlockPos pos) {}
    record Layer(float u0,float u1,float v0,float v1,int tint) {
        Layer(TextureAtlasSprite s,int tint){this(s.getU0(),s.getU1(),s.getV0(),s.getV1(),tint);}
    }
    record Material(Layer[] faces,Layer[] overlays,int[] costs) {
        Material(Layer[] faces,Layer[] overlays){this(faces,overlays,StormDebris.costs(overlays));}
    }
    private final Sample[][] columns=new Sample[COLUMNS][];
    record Ground(BlockPos pos,boolean water,boolean lava,BlockState state,BlockPos floor) {}
    final Ground[] groundPoints=new Ground[COLUMNS];
    private final Map<Sample,Material> baked=new HashMap<>();
    private Sample[] pool=new Sample[0], assigned=new Sample[0];
    private long[] generations=new long[0];
    private int cursor;
    private Sample fallback;
    private Object atlas;
    private boolean frozen;

    static boolean valid(ClientLevel world,BlockPos pos,BlockState s) {
        if(s.isAir() || s.hasBlockEntity() || !s.getFluidState().isEmpty() || s.getRenderShape()!=RenderShape.MODEL
                || !CommandBlockWitherEntity.canDestroyBlock(s) || s.is(BlockTags.WITHER_IMMUNE)
                || s.is(Blocks.STRUCTURE_VOID) || s.is(Blocks.STRUCTURE_BLOCK) || s.is(Blocks.JIGSAW)
                || s.is(Blocks.END_GATEWAY) || s.is(Blocks.NETHER_PORTAL) || s.is(BlockTags.LEAVES)
                || s.getDestroySpeed(world,pos)<0 || !s.isCollisionShapeFullBlock(world,pos)) return false;
        // 沙子、黏土、雪层下的雪块等可完整遮挡；拒绝玻璃、隐形空气墙和非实心装饰。
        return s.canOcclude() || s.is(BlockTags.LOGS);
    }

    void tick(ClientLevel world,Vec3 center,float radius,boolean gone) {
        frozen=gone;
        if(gone) return;
        if(fallback==null) fallback=new Sample((world.dimension()==Level.END?Blocks.END_STONE:
                world.dimension()==Level.NETHER?Blocks.NETHERRACK:Blocks.STONE).defaultBlockState(),BlockPos.ZERO);
        // 初次只取中心列，随后每刻补一列。下界从自身所在层下探，遇到空气之前跳过顶部岩层。
        int i=cursor++ & (COLUMNS-1);
        double angle=i*2*Math.PI/COLUMNS;
        double r=i==0?0:Math.min(radius,16)*((i*7)%COLUMNS)/(COLUMNS-1.0);
        int x=Mth.floor(center.x+Math.cos(angle)*r),z=Mth.floor(center.z+Math.sin(angle)*r);
        boolean roof=world.dimensionType().hasCeiling();
        int ceiling=roof?world.getMinBuildHeight()+world.dimensionType().logicalHeight():world.getMaxBuildHeight();
        int top=Math.min(Mth.floor(center.y),Math.min(ceiling,world.getMaxBuildHeight())-1);
        BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos(x,top,z);
        if(!world.hasChunkAt(pos)) return;
        Sample[] found=new Sample[3];
        BlockPos liquid=null;
        boolean lava=false;
        groundPoints[i]=null;
        int count=0,ground=0;
        for(int y=top;y>=world.getMinBuildHeight();y--) {
            pos.setY(y);
            BlockState s=world.getBlockState(pos);
            if(liquid==null && !s.getFluidState().isEmpty()) {
                liquid=pos.immutable(); lava=s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA);
            }
            if(roof) {
                if(s.isAir() || !s.getFluidState().isEmpty()) roof=false;
                continue;
            }
            if(!valid(world,pos,s)) continue;
            if(count>0 && y<ground-6) break;
            if(count==0) {
                ground=y;
                groundPoints[i]=new Ground(liquid==null?pos.immutable():liquid,liquid!=null&&!lava,lava,s,pos.immutable());
            }
            // 地表、浅层和下部基质，海床不按水面高度截断。
            if(count==2 && y>ground-6 && world.dimension()!=Level.END) continue;
            found[count++]=new Sample(s,pos.immutable());
            if(count==found.length) break;
        }
        columns[i]=Arrays.copyOf(found,count);
        int n=0;
        for(Sample[] column:columns) if(column!=null) n+=column.length;
        pool=new Sample[n];
        int at=0;
        for(Sample[] column:columns) if(column!=null) {
            System.arraycopy(column,0,pool,at,column.length);
            at+=column.length;
        }
        if(i==0) {
            var retained=new java.util.HashSet<>(Arrays.asList(assigned));
            retained.addAll(Arrays.asList(pool));
            baked.keySet().retainAll(retained);
        }
    }
    void prepare(int count) {
        if(assigned.length<count) {
            assigned=Arrays.copyOf(assigned,count);
            generations=Arrays.copyOf(generations,count);
        }
        // 资源包重载后旧精灵坐标失效，但不改变每组碎块的地形身份。
        var marker=Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.STONE.defaultBlockState());
        if(atlas!=marker){baked.clear();atlas=marker;}
    }
    static int pick(int key,long cycle,int size) {
        int hash=key^(int)(cycle*0x9e3779b9L);
        hash^=hash>>>16;hash*=0x7feb352d;hash^=hash>>>15;
        return Math.floorMod(hash,size);
    }
    Material material(int index,int key,long cycle) {
        if(assigned[index]==null || (!frozen && generations[index]!=cycle)) {
            generations[index]=cycle;
            assigned[index]=pool.length==0?fallback:pool[pick(key,cycle,pool.length)];
        }
        Sample sample=assigned[index];
        if(sample==null) return null;
        return baked.computeIfAbsent(sample,StormTerrain::bake);
    }
    private static Material bake(Sample sample) {
        Minecraft mc=Minecraft.getInstance();
        BlockState s=sample.state;
        var model=mc.getBlockRenderer().getBlockModel(s);
        var fallback=new Layer(model.getParticleIcon(),-1);
        Layer[] faces=new Layer[6], overlays=new Layer[6];
        Arrays.fill(faces,fallback);
        RandomSource random=RandomSource.create(0);
        for(int i=0;i<SIDES.length;i++) {
            random.setSeed(0);
            var quads=model.getQuads(s,SIDES[i],random);
            for(int j=0;j<Math.min(2,quads.size());j++) {
                BakedQuad q=quads.get(j);
                int tint=q.isTinted()?mc.getBlockColors().getColor(s,mc.level!=null && mc.level.hasChunkAt(sample.pos)?mc.level:null,
                        mc.level!=null && mc.level.hasChunkAt(sample.pos)?sample.pos:null,q.getTintIndex()):-1;
                Layer layer=new Layer(q.getSprite(),tint);
                if(j==0) faces[i]=layer; else overlays[i]=layer;
            }
        }
        return new Material(faces,overlays);
    }
}
