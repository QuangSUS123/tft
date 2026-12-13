package com.quang.tft;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TftMod.MODID)
public class NpcSpawner {
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel overworld = player.getServer().overworld();

        NpcData data = overworld.getDataStorage()
                .computeIfAbsent(NpcData::load, NpcData::new, "tft_npc");
        if (data.spawned) return;

        // Giữ chunk (0, 0) luôn được nạp để NPC không biến mất
        overworld.setChunkForced(0, 0, true);
        overworld.getChunk(0, 0);
        int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);

        ShopNpc npc = ModEntities.SHOP_NPC.get().create(overworld);
        if (npc == null) return;
        npc.moveTo(0.5, y, 0.5, 180f, 0f);
        overworld.addFreshEntity(npc);

        overworld.setDefaultSpawnPos(new BlockPos(0, y, 3), 0f);
        player.teleportTo(0.5, y, 3.5);

        data.spawned = true;
        data.setDirty();
    }
}
