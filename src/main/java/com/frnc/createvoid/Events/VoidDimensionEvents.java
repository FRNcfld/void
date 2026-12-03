package com.frnc.createvoid.Events;

import com.frnc.createvoid.CreateVoid;
import com.frnc.createvoid.world.dimension.ModDimension;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerSpawnPhantomsEvent;
import net.minecraftforge.event.level.SleepFinishedTimeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 虚空维度的睡眠与幻翼修正。
 * <p>
 * 非主世界维度使用 {@code DerivedLevelData}：时间从主世界读取，但
 * {@code setDayTime} 是空操作。原版在虚空维度完成睡眠时会调用
 * {@code ServerLevel#setDayTime} 跳过夜晚，结果什么都没发生，夜晚不会结束。
 * 这里把跳过夜晚后的时间写到主世界（全维度共享的时间源），虚空维度会立刻读到。
 * </p>
 * <p>
 * 同时禁止幻翼在虚空维度生成，避免夜晚不跳过时继续积累幻翼。
 * </p>
 */
@Mod.EventBusSubscriber(modid = CreateVoid.MOD_ID)
public class VoidDimensionEvents {

    @SubscribeEvent
    public static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!level.dimension().equals(ModDimension.VOID_LEVEL_KEY)) {
            return;
        }
        // 虚空维度自身的时间是派生自主世界的，必须写主世界才能生效
        level.getServer().overworld().setDayTime(event.getNewTime());
    }

    @SubscribeEvent
    public static void onSpawnPhantoms(PlayerSpawnPhantomsEvent event) {
        Player player = event.getEntity();
        if (player.level().dimension().equals(ModDimension.VOID_LEVEL_KEY)) {
            event.setResult(Event.Result.DENY);
        }
    }
}
