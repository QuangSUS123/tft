package com.quang.tft;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TftMod.MODID);

    /** Hệ số chỉ số của đồ ánh sáng (khớp ô B1 sheet Mảnh gốc) */
    public static final double RADIANT_MULTIPLIER = 2.0;

    /** 8 mảnh gốc, dùng cho gacha */
    public static final List<RegistryObject<Item>> COMPONENTS = new ArrayList<>();

    private record Comp(Supplier<Attribute> attribute, double amount) {}

    /** Chỉ số 8 mảnh gốc: id mảnh -> thuộc tính và giá trị */
    private static final Map<String, Comp> COMP = new HashMap<>();
    /** Công thức ghép: "mảnh1+mảnh2" (đã sắp xếp) -> đồ hoàn chỉnh */
    public static final Map<String, RegistryObject<Item>> COMBINATIONS = new HashMap<>();
    /** 35 đồ hoàn chỉnh (bản thường), dùng để chia cho quái */
    public static final List<RegistryObject<Item>> COMPLETED = new ArrayList<>();
    /** 12 đồ Ornn, dùng cho gacha ở shop */
    public static final List<RegistryObject<Item>> ORNN = new ArrayList<>();
    /** id đồ hoàn chỉnh -> bản ánh sáng */
    public static final Map<String, RegistryObject<Item>> RADIANT = new HashMap<>();

    static {
        COMP.put("bf_sword", new Comp(() -> Attributes.ATTACK_DAMAGE, 2.0));
        COMP.put("needlessly_large_rod", new Comp(ModAttributes.ABILITY_POWER, 0.15));
        COMP.put("tear_of_the_goddess", new Comp(ModAttributes.COOLDOWN_REDUCTION, 0.10));
        COMP.put("chain_vest", new Comp(() -> Attributes.ARMOR, 2.0));
        COMP.put("negatron_cloak", new Comp(ModAttributes.MAGIC_RESISTANCE, 0.10));
        COMP.put("giants_belt", new Comp(() -> Attributes.MAX_HEALTH, 4.0));
        COMP.put("recurve_bow", new Comp(() -> Attributes.ATTACK_SPEED, 0.3));
        COMP.put("sparring_gloves", new Comp(ModAttributes.CRIT_CHANCE, 0.08));
    }

    // ----- 8 mảnh gốc (không đeo được) -----
    public static final RegistryObject<Item> BF_SWORD = component("bf_sword");
    public static final RegistryObject<Item> NEEDLESSLY_LARGE_ROD = component("needlessly_large_rod");
    public static final RegistryObject<Item> TEAR_OF_THE_GODDESS = component("tear_of_the_goddess");
    public static final RegistryObject<Item> CHAIN_VEST = component("chain_vest");
    public static final RegistryObject<Item> NEGATRON_CLOAK = component("negatron_cloak");
    public static final RegistryObject<Item> GIANTS_BELT = component("giants_belt");
    public static final RegistryObject<Item> RECURVE_BOW = component("recurve_bow");
    public static final RegistryObject<Item> SPARRING_GLOVES = component("sparring_gloves");

    public static final RegistryObject<Item> RADIANT_ESSENCE = ITEMS.register("radiant_essence",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));

    // ----- 35 đồ hoàn chỉnh (mỗi đồ có thêm bản ánh sáng) -----
    static {
        completed("deathblade", "bf_sword", "bf_sword");
        completed("edge_of_night", "bf_sword", "chain_vest");
        completed("steraks_gage", "bf_sword", "giants_belt");
        completed("bloodthirster", "bf_sword", "negatron_cloak");
        completed("giant_slayer", "bf_sword", "recurve_bow");
        completed("infinity_edge", "bf_sword", "sparring_gloves");
        completed("spear_of_shojin", "bf_sword", "tear_of_the_goddess");
        completed("bramble_vest", "chain_vest", "chain_vest");
        completed("sunfire_cape", "chain_vest", "giants_belt");
        completed("crownguard", "chain_vest", "needlessly_large_rod");
        completed("gargoyle_stoneplate", "chain_vest", "negatron_cloak");
        completed("titans_resolve", "chain_vest", "recurve_bow");
        completed("steadfast_heart", "chain_vest", "sparring_gloves");
        completed("protectors_vow", "chain_vest", "tear_of_the_goddess");
        completed("warmogs_armor", "giants_belt", "giants_belt");
        completed("morellonomicon", "giants_belt", "needlessly_large_rod");
        completed("evenshroud", "giants_belt", "negatron_cloak");
        completed("nashors_tooth", "giants_belt", "recurve_bow");
        completed("strikers_flail", "giants_belt", "sparring_gloves");
        completed("spirit_visage", "giants_belt", "tear_of_the_goddess");
        completed("rabadons_deathcap", "needlessly_large_rod", "needlessly_large_rod");
        completed("ionic_spark", "needlessly_large_rod", "negatron_cloak");
        completed("guinsoos_rageblade", "needlessly_large_rod", "recurve_bow");
        completed("jeweled_gauntlet", "needlessly_large_rod", "sparring_gloves");
        completed("archangels_staff", "needlessly_large_rod", "tear_of_the_goddess");
        completed("dragons_claw", "negatron_cloak", "negatron_cloak");
        completed("krakens_fury", "negatron_cloak", "recurve_bow");
        completed("quicksilver", "negatron_cloak", "sparring_gloves");
        completed("adaptive_helm", "negatron_cloak", "tear_of_the_goddess");
        completed("red_buff", "recurve_bow", "recurve_bow");
        completed("last_whisper", "recurve_bow", "sparring_gloves");
        completed("void_staff", "recurve_bow", "tear_of_the_goddess");
        completed("thiefs_gloves", "sparring_gloves", "sparring_gloves");
        completed("hand_of_justice", "sparring_gloves", "tear_of_the_goddess");
        completed("blue_buff", "tear_of_the_goddess", "tear_of_the_goddess");
    }

    // ----- 12 đồ Ornn (mua ngẫu nhiên ở shop) -----
    static {
        ornn("deaths_defiance", t -> t.stat(() -> Attributes.MAX_HEALTH, 4.0));
        ornn("diamond_hands", t -> t.stat(() -> Attributes.ARMOR, 2.0));
        ornn("eternal_winter", t -> t.stat(ModAttributes.MAGIC_RESISTANCE, 0.10));
        ornn("prowlers_claw", t -> t.stat(ModAttributes.CRIT_CHANCE, 0.12));
        ornn("lightshield_crest", t -> t.stat(() -> Attributes.ARMOR, 2.0).stat(ModAttributes.MAGIC_RESISTANCE, 0.10));
        ornn("mittens", t -> t.stat(() -> Attributes.MAX_HEALTH, 4.0));
        ornn("wits_end", t -> t.stat(() -> Attributes.ATTACK_SPEED, 0.2));
        ornn("deathfire_grasp", t -> t.stat(ModAttributes.ABILITY_POWER, 0.15));
        ornn("aegis_of_dawn", t -> t.stat(() -> Attributes.ARMOR, 3.0));
        ornn("rapid_firecannon", t -> t.stat(() -> Attributes.ATTACK_SPEED, 0.3));
        ornn("statikk_shiv", t -> t.stat(ModAttributes.COOLDOWN_REDUCTION, 0.10));
        ornn("zekes_bleak_herald", t -> t.stat(() -> Attributes.MAX_HEALTH, 4.0));
    }

    private static void ornn(String id, java.util.function.Consumer<TftItem> stats) {
        ORNN.add(ITEMS.register(id, () -> {
            TftItem item = new TftItem(false);
            item.ornn();
            item.desc("item.tft." + id + ".desc");
            stats.accept(item);
            return item;
        }));
    }

    private static RegistryObject<Item> component(String id) {
        RegistryObject<Item> obj = ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(16)));
        COMPONENTS.add(obj);
        return obj;
    }

    private static void completed(String id, String a, String b) {
        RegistryObject<Item> normal = ITEMS.register(id, () -> build(id, a, b, 1.0, false));
        RegistryObject<Item> radiant = ITEMS.register(id + "_radiant",
                () -> build(id, a, b, RADIANT_MULTIPLIER, true));
        COMBINATIONS.put(key(a, b), normal);
        COMPLETED.add(normal);
        RADIANT.put(id, radiant);
    }

    private static TftItem build(String id, String a, String b, double multiplier, boolean radiant) {
        TftItem item = new TftItem(radiant);
        item.desc("item.tft." + id + ".desc");
        for (String part : new String[] {a, b}) {
            Comp c = COMP.get(part);
            item.stat(c.attribute(), c.amount() * multiplier);
        }
        return item;
    }

    public static String key(String a, String b) {
        return a.compareTo(b) <= 0 ? a + "+" + b : b + "+" + a;
    }

    public static boolean isComponent(String id) {
        return COMP.containsKey(id);
    }
}
