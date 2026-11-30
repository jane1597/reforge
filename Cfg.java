package com.reforgedleveling;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class Cfg {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue MODIFIERS;
    public static final ModConfigSpec.BooleanValue AUTO_ROLL;
    public static final ModConfigSpec.DoubleValue NO_MOD_CHANCE;
    public static final ModConfigSpec.IntValue REFORGE_COST;
    public static final ModConfigSpec.BooleanValue LEVELING;
    public static final ModConfigSpec.IntValue MAX_LEVEL;
    public static final ModConfigSpec.IntValue XP_BASE;
    public static final ModConfigSpec.DoubleValue XP_PER_DAMAGE;
    public static final ModConfigSpec.DoubleValue KILL_XP_PER_HEALTH;
    public static final ModConfigSpec.DoubleValue ARMOR_XP_PER_DAMAGE;
    public static final ModConfigSpec.DoubleValue DAMAGE_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue ARMOR_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue TOUGHNESS_PER_LEVEL;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;
    public static final ModConfigSpec.BooleanValue COMPOUND;
    public static final ModConfigSpec.DoubleValue MINING_PER_LEVEL;
    public static final ModConfigSpec.BooleanValue ENCHANT_SCALING;
    public static final ModConfigSpec.IntValue ENCHANT_EVERY;
    public static final ModConfigSpec.IntValue ENCHANT_CAP;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ENCHANT_BLACKLIST;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("modifiers");
        MODIFIERS = b.comment("Terraria-style modifiers (Legendary, Godly, Broken...) on weapons and armor.")
                .define("enabled", true);
        AUTO_ROLL = b.comment("Roll a modifier the first time an unmodified weapon/armor is in a player's inventory (crafted, looted, picked up).")
                .define("autoRoll", true);
        NO_MOD_CHANCE = b.comment("Chance an item rolls with no modifier at all.")
                .defineInRange("noModifierChance", 0.15, 0.0, 1.0);
        REFORGE_COST = b.comment("XP levels a reforge costs at the anvil (item + Reforge Stone).")
                .defineInRange("reforgeLevelCost", 5, 1, 100);
        b.pop();
        b.push("leveling");
        LEVELING = b.define("enabled", true);
        MAX_LEVEL = b.defineInRange("maxLevel", 30, 1, 1000);
        XP_BASE = b.comment("XP for level 1. Next levels need base * (level+1)^1.4.")
                .defineInRange("xpBase", 40, 1, 100000);
        XP_PER_DAMAGE = b.comment("Weapon XP per point of damage dealt.")
                .defineInRange("weaponXpPerDamage", 1.0, 0.0, 1000.0);
        KILL_XP_PER_HEALTH = b.comment("Bonus weapon XP on a kill, per point of the victim's max health.")
                .defineInRange("killXpPerMaxHealth", 1.0, 0.0, 1000.0);
        ARMOR_XP_PER_DAMAGE = b.comment("Armor XP per point of damage taken by the wearer.")
                .defineInRange("armorXpPerDamage", 1.5, 0.0, 1000.0);
        DAMAGE_PER_LEVEL = b.comment("Each level adds this fraction of the weapon's own damage (0.5 = +50% of base per level, not compounding: 12 damage -> +6 per level).")
                .defineInRange("damagePerLevel", 0.5, 0.0, 100.0);
        ARMOR_PER_LEVEL = b.comment("Armor bonus per level, as a fraction of the piece's own armor (0.25 = +25% of base per level).")
                .defineInRange("armorPerLevel", 0.25, 0.0, 100.0);
        COMPOUND = b.comment("false: each level adds rate x base (additive, 4 damage at 50% -> level 5 = 14). true: each level multiplies by (1+rate) (4 -> level 5 = 30.4). Compounding explodes at high levels, so lower maxLevel or the rates if you turn it on.")
                .define("compoundLevels", false);
        MINING_PER_LEVEL = b.comment("Tools (anything with a mining speed): extra mining speed per level, as a fraction of the tool's own speed, same additive/compound rule as damage.")
                .defineInRange("miningSpeedPerLevel", 0.5, 0.0, 100.0);
        TOUGHNESS_PER_LEVEL = b.comment("Toughness bonus per level, as a fraction of the piece's own toughness.")
                .defineInRange("toughnessPerLevel", 0.25, 0.0, 100.0);
        b.pop();
        b.push("enchantScaling");
        ENCHANT_SCALING = b.comment("Every N item levels the item's enchantment levels grow: x2 at the first milestone, then x3, x4... of the original (Looting III -> VI -> IX -> XII). Works on modded enchantments. Single-level enchants (Mending, Silk Touch) are skipped.")
                .define("enabled", true);
        ENCHANT_EVERY = b.defineInRange("everyLevels", 10, 1, 1000);
        ENCHANT_CAP = b.comment("Never raise an enchantment above this level.").defineInRange("maxEnchantLevel", 30, 1, 255);
        ENCHANT_BLACKLIST = b.comment("Enchantment ids that never scale, e.g. [\"minecraft:looting\", \"somemod:thing\"].")
                .defineListAllowEmpty("blacklist", List.of(), () -> "", o -> o instanceof String);
        b.pop();
        BLACKLIST = b.comment("Item ids that never get modifiers or levels, e.g. [\"minecraft:turtle_helmet\"].")
                .defineListAllowEmpty("blacklist", List.of(), () -> "", o -> o instanceof String);
        SPEC = b.build();
    }

    private Cfg() {}
}
