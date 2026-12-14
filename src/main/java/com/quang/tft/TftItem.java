package com.quang.tft;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class TftItem extends Item implements ICurioItem {
    private record Stat(Supplier<Attribute> attribute, double amount) {}

    private final List<Stat> stats = new ArrayList<>();
    private final boolean radiant;
    private String descKey;

    public TftItem(boolean radiant) {
        super(new Item.Properties().stacksTo(1));
        this.radiant = radiant;
    }

    public TftItem stat(Supplier<Attribute> attribute, double amount) {
        stats.add(new Stat(attribute, amount));
        return this;
    }

    /** Khóa ngôn ngữ của mô tả hiệu ứng riêng (hiện trong tooltip). */
    public TftItem desc(String key) {
        this.descKey = key;
        return this;
    }

    /** Đồ ánh sáng có hiệu ứng lấp lánh */
    @Override
    public boolean isFoil(ItemStack stack) {
        return radiant || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (descKey != null) {
            tooltip.add(Component.translatable(descKey).withStyle(ChatFormatting.GRAY));
        }
        if (radiant) {
            tooltip.add(Component.translatable("tft.tooltip.radiant").withStyle(ChatFormatting.GOLD));
        }
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(
            SlotContext slotContext, UUID uuid, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> map = LinkedHashMultimap.create();
        for (int i = 0; i < stats.size(); i++) {
            Stat s = stats.get(i);
            UUID id = UUID.nameUUIDFromBytes((uuid + "/" + i).getBytes(StandardCharsets.UTF_8));
            map.put(s.attribute().get(),
                    new AttributeModifier(id, "tft_item_stat", s.amount(),
                            AttributeModifier.Operation.ADDITION));
        }
        return map;
    }

    /** Gắn chỉ số của trang bị này lên quái (vĩnh viễn). slot dùng để phân biệt các món trên cùng một quái. */
    public void applyTo(LivingEntity entity, int slot) {
        for (int i = 0; i < stats.size(); i++) {
            Stat s = stats.get(i);
            AttributeInstance instance = entity.getAttribute(s.attribute().get());
            if (instance == null) continue;
            UUID id = UUID.nameUUIDFromBytes(("tft_mob/" + slot + "/" + i).getBytes(StandardCharsets.UTF_8));
            instance.removeModifier(id);
            instance.addPermanentModifier(new AttributeModifier(id, "tft_mob_gear", s.amount(),
                    AttributeModifier.Operation.ADDITION));
        }
    }
}
