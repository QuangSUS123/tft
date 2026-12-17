package com.quang.tft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Quái thù địch mang trang bị ngẫu nhiên. Số món bằng số món nhiều nhất mà một
 * người chơi đang đeo. Trang bị chỉ cộng chỉ số và hiện tên trên đầu, không rớt ra.
 */
@Mod.EventBusSubscriber(modid = TftMod.MODID)
public class MobGear {
    private static final String KEY = "TftGear";
    /** Danh sách id trang bị của quái, cách nhau bằng dấu phẩy (đọc bởi GearEffects) */
    public static final String IDS_KEY = "TftGearIds";
    private static final int MAX_NAMES_SHOWN = 3;

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Mob mob)) return;

        // Boss (tag forge:bosses) và các thực thể liệt kê trong tft:gear_wearers luôn được mang trang bị,
        // kể cả khi chúng không phải quái thù địch hoặc đã có tên riêng.
        boolean forced = mob.getType().is(Tags.EntityTypes.BOSSES) || mob.getType().is(ModTags.GEAR_WEARERS);
        if (!forced && !(mob instanceof Enemy)) return;
        if (!forced && mob.hasCustomName()) return;

        CompoundTag data = mob.getPersistentData();
        if (data.contains(KEY)) return; // đã xử lý rồi (kể cả khi nạp lại chunk)
        data.putBoolean(KEY, true);

        MinecraftServer server = mob.getServer();
        if (server == null || ModItems.COMPLETED.isEmpty()) return;
        int count = maxEquipped(server);
        if (count <= 0) return;

        List<Item> picked = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            RegistryObject<Item> pick = ModItems.COMPLETED.get(mob.getRandom().nextInt(ModItems.COMPLETED.size()));
            picked.add(pick.get());
        }

        for (int i = 0; i < picked.size(); i++) {
            if (picked.get(i) instanceof TftItem item) item.applyTo(mob, i);
        }
        List<String> ids = new ArrayList<>();
        for (Item item : picked) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
            if (key != null) ids.add(key.getPath());
        }
        data.putString(IDS_KEY, String.join(",", ids));

        mob.setHealth(mob.getMaxHealth());

        // Chỉ hiện tên trang bị trên đầu quái
        MutableComponent name = Component.empty();
        if (forced) {
            name.append(mob.hasCustomName() ? mob.getCustomName() : mob.getType().getDescription()).append(": ");
        }
        int shown = Math.min(MAX_NAMES_SHOWN, picked.size());
        for (int i = 0; i < shown; i++) {
            if (i > 0) name.append(", ");
            name.append(Component.translatable(picked.get(i).getDescriptionId()));
        }
        if (picked.size() > shown) name.append(" +" + (picked.size() - shown));
        mob.setCustomName(name);
        mob.setCustomNameVisible(true);
    }

    private static int maxEquipped(MinecraftServer server) {
        int max = 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            max = Math.max(max, equipped(player));
        }
        return max;
    }

    private static int equipped(ServerPlayer player) {
        int[] count = {0};
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            ICurioStacksHandler stacks = handler.getCurios().get("tft_item");
            if (stacks == null) return;
            IDynamicStackHandler slots = stacks.getStacks();
            for (int i = 0; i < slots.getSlots(); i++) {
                if (!slots.getStackInSlot(i).isEmpty()) count[0]++;
            }
        });
        return count[0];
    }
}
