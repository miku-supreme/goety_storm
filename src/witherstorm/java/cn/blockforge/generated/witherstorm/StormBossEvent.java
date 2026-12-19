package cn.blockforge.generated.witherstorm;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;

/** 原版 Boss 包透传事件 UUID。保留随机低位，形态不依赖译名、颜色或客户端实体追踪范围。 */
final class StormBossEvent extends ServerBossEvent {
    private final UUID barId;

    StormBossEvent(boolean full, Component name, BossBarColor color, BossBarOverlay overlay) {
        super(name, color, overlay);
        barId = StormBarLayout.tag(super.getId(), full);
    }

    @Override public UUID getId() { return barId; }
}
