package cn.blockforge.generated.witherstorm;

import java.nio.file.Files;
import net.minecraftforge.fml.ModList;

/** 相同内部版本有多个发行包。只检验本体包内文件，不加载可选类，不受资源包覆盖影响。 */
final class SupremeFeatures {
    private SupremeFeatures() {}
    private static boolean present(String path){
        var file=ModList.get().getModFileById("goety_supreme").getFile();
        return Files.isRegularFile(file.findResource(path));
    }
    static final boolean WITHER_EYES=present("assets/goety_supreme/textures/entity/wither_servant_storm_eyes.png");
    static final boolean SKELETON_SCALE=present("cn/blockforge/generated/goetysupreme/mixin/StormSkeletonScaleMixin.class");
    static final boolean SKULL_FX=present("cn/blockforge/generated/goetysupreme/network/ShotStyle.class")
            && present("cn/blockforge/generated/goetysupreme/renderer/ClientMissileEffects.class");
}
