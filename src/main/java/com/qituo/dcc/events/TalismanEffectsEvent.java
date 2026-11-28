package com.qituo.dcc.events;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.qituo.dcc.talismans.RabbitTalisman;
import com.qituo.dcc.effects.TalismanEffects;

@Mod.EventBusSubscriber(modid = "dcc")
public class TalismanEffectsEvent {
    
    private static final int REFRESH_INTERVAL = 200;
    
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        
        Player player = event.player;
        
        // 每个玩家独立按自身 tickCount 计时，避免多玩家共享计数器导致刷新错位
        if (RabbitTalisman.isChickenRabbitPowerActive(player)
                && player.tickCount % REFRESH_INTERVAL == 0) {
            // 鸡之力 II：真无限，仅在缺失时补回（死亡、牛奶清除后自动恢复）
            if (!player.hasEffect(TalismanEffects.CHICKEN_POWER.get())) {
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    TalismanEffects.CHICKEN_POWER.get(),
                    net.minecraft.world.effect.MobEffectInstance.INFINITE_DURATION,
                    1,
                    false,
                    false,
                    true
                ));
            }
            
            // 速度/跳跃：每 200 tick 无条件续 300 tick。
            // 旧逻辑"仅缺失时补 300 tick + 200 tick 检查一次"会让效果每轮断档 100 tick。
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                MobEffects.MOVEMENT_SPEED,
                300,
                1,
                false,
                false,
                false
            ));
            
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                MobEffects.JUMP,
                300,
                2,
                false,
                false,
                false
            ));
            
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
        }
    }
    
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();
        
        if (RabbitTalisman.isChickenRabbitPowerActive(player)) {
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                TalismanEffects.CHICKEN_POWER.get(),
                net.minecraft.world.effect.MobEffectInstance.INFINITE_DURATION,
                1,
                false,
                false,
                true
            ));
            
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                MobEffects.MOVEMENT_SPEED,
                300,
                1,
                false,
                false,
                false
            ));
            
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                MobEffects.JUMP,
                300,
                2,
                false,
                false,
                false
            ));
        }
    }
    
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        
        if (RabbitTalisman.isChickenRabbitPowerActive(player)) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        }
    }
}
