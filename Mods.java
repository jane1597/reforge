package com.reforgedleveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Modifier definitions, classification of items, rolling and level math. */
public final class Mods {
    public enum Kind { WEAPON, ARMOR }

    public record Cls(Kind kind, EquipmentSlotGroup group) {}

    /** Fractions: dmg 0.10 = +10%. crit is an extra crit chance. Everything else is a flat add. */
    public record Def(String id, String name, Kind kind, int weight,
                      double dmg, double spd, double crit, double kb, double reach,
                      double armor, double tough, double hp, double move, double kbres, double luck) {
        public double score() {
            return dmg * 3 + spd * 2 + crit * 3 + kb * 0.3 + reach * 0.5
                    + armor * 0.15 + tough * 0.2 + hp * 0.03 + move * 3 + kbres * 1.5 + luck * 0.1;
        }

        public ChatFormatting color() {
            double s = score();
            if (s < -0.03) return ChatFormatting.RED;
            if (s < 0.03) return ChatFormatting.WHITE;
            if (s < 0.14) return ChatFormatting.GREEN;
            if (s < 0.28) return ChatFormatting.AQUA;
            if (s < 0.45) return ChatFormatting.LIGHT_PURPLE;
            return ChatFormatting.GOLD;
        }
    }

    public static final List<Def> ALL = new ArrayList<>();
    private static final Set<String> INITIAL_BAD_WEAPON_PREFIXES = Set.of(
            "broken", "damaged", "shoddy", "weak", "slow", "sluggish", "lazy");

    private static void w(String id, String name, int wt, double dmg, double spd, double crit, double kb, double reach) {
        ALL.add(new Def(id, name, Kind.WEAPON, wt, dmg, spd, crit, kb, reach, 0, 0, 0, 0, 0, 0));
    }

    private static void a(String id, String name, int wt, double armor, double tough, double hp, double move, double kbres, double luck) {
        ALL.add(new Def(id, name, Kind.ARMOR, wt, 0, 0, 0, 0, 0, armor, tough, hp, move, kbres, luck));
    }

    static {
        // Terraria-inspired universal/common weapon prefixes.
        // Damage, speed, critical chance and knockback are fractions (0.10 = +10%).
        // This project applies a shared weapon pool because Minecraft does not expose
        // Terraria's weapon-class eligibility rules in a loader-independent way.
        w("keen", "Keen", 1, 0.00, 0.00, 0.03, 0.00, 0.00);
        w("superior", "Superior", 1, 0.10, 0.00, 0.03, 0.10, 0.00);
        w("forceful", "Forceful", 1, 0.00, 0.00, 0.00, 0.15, 0.00);
        w("broken", "Broken", 1, -0.30, 0.00, 0.00, -0.20, 0.00);
        w("damaged", "Damaged", 1, -0.15, 0.00, 0.00, 0.00, 0.00);
        w("shoddy", "Shoddy", 1, -0.10, 0.00, 0.00, -0.15, 0.00);
        w("hurtful", "Hurtful", 1, 0.10, 0.00, 0.00, 0.00, 0.00);
        w("strong", "Strong", 1, 0.00, 0.00, 0.00, 0.15, 0.00);
        w("unpleasant", "Unpleasant", 1, 0.05, 0.00, 0.00, 0.15, 0.00);
        w("weak", "Weak", 1, 0.00, 0.00, 0.00, -0.20, 0.00);
        w("ruthless", "Ruthless", 1, 0.18, 0.00, 0.00, -0.10, 0.00);
        w("godly", "Godly", 1, 0.15, 0.00, 0.05, 0.15, 0.00);
        w("demonic", "Demonic", 1, 0.15, 0.00, 0.05, 0.00, 0.00);
        w("zealous", "Zealous", 1, 0.00, 0.00, 0.05, 0.00, 0.00);
        w("quick", "Quick", 1, 0.00, 0.10, 0.00, 0.00, 0.00);
        w("deadly", "Deadly", 1, 0.10, 0.10, 0.00, 0.00, 0.00);
        w("agile", "Agile", 1, 0.00, 0.10, 0.03, 0.00, 0.00);
        w("nimble", "Nimble", 1, 0.00, 0.05, 0.00, 0.00, 0.00);
        w("murderous", "Murderous", 1, 0.07, 0.06, 0.03, 0.00, 0.00);
        w("slow", "Slow", 1, 0.00, -0.15, 0.00, 0.00, 0.00);
        w("sluggish", "Sluggish", 1, 0.00, -0.20, 0.00, 0.00, 0.00);
        w("lazy", "Lazy", 1, 0.00, -0.08, 0.00, 0.00, 0.00);
        w("annoying", "Annoying", 1, -0.20, -0.15, 0.00, 0.00, 0.00);
        w("nasty", "Nasty", 1, 0.05, 0.10, 0.02, -0.10, 0.00);
        w("sharp", "Sharp", 1, 0.15, 0.00, 0.00, 0.00, 0.00);

        // Separate custom armor pool. Terraria does not prefix armor itself;
        // these are Minecraft armor-focused equivalents inspired by accessory stats.
        a("paragon", "Paragon", 1, 3.0, 2.0, 4.0, 0.05, 0.10, 0.5);
        a("bulwark", "Bulwark", 2, 3.0, 2.0, 0.0, 0.00, 0.10, 0.0);
        a("warding", "Warding", 3, 2.5, 1.0, 0.0, 0.00, 0.00, 0.0);
        a("armored", "Armored", 4, 2.0, 0.0, 0.0, 0.00, 0.00, 0.0);
        a("guarding", "Guarding", 6, 1.5, 0.0, 0.0, 0.00, 0.00, 0.0);
        a("sturdy", "Sturdy", 8, 1.0, 0.0, 0.0, 0.00, 0.00, 0.0);
        a("immovable", "Immovable", 3, 1.0, 1.0, 0.0, 0.00, 0.15, 0.0);
        a("hale", "Hale", 3, 1.0, 0.0, 4.0, 0.00, 0.00, 0.0);
        a("vital", "Vital", 5, 0.0, 0.0, 2.0, 0.00, 0.00, 0.0);
        a("swift", "Swift", 3, 1.0, 0.0, 0.0, 0.08, 0.00, 0.0);
        a("agile", "Agile", 6, 0.0, 0.0, 0.0, 0.05, 0.00, 0.0);
        a("lucky", "Lucky", 4, 0.0, 0.0, 0.0, 0.00, 0.00, 0.5);
        a("brittle", "Brittle", 5, -1.0, 0.0, 0.0, 0.00, 0.00, 0.0);
        a("worn", "Worn", 5, -1.5, 0.0, 0.0, 0.00, 0.00, 0.0);
        a("frail", "Frail", 4, 0.0, 0.0, -2.0, 0.00, 0.00, 0.0);
        a("heavy", "Heavy", 4, 1.0, 0.0, 0.0, -0.05, 0.10, 0.0);
        a("cursed", "Cursed", 3, -1.0, 0.0, -2.0, -0.05, 0.00, -0.5);
    }

    public static Def find(String id, Kind kind) {
        for (Def d : ALL) if (d.kind() == kind && d.id().equals(id)) return d;
        return null;
    }

    public static Def findAny(String id) {
        for (Def d : ALL) if (d.id().equals(id)) return d;
        return null;
    }

    private static boolean armorGroup(EquipmentSlotGroup g) {
        return switch (g) {
            case HEAD, CHEST, LEGS, FEET, BODY, ARMOR -> true;
            default -> false;
        };
    }

    private static boolean weaponGroup(EquipmentSlotGroup g) {
        return g == EquipmentSlotGroup.MAINHAND || g == EquipmentSlotGroup.ANY || g == EquipmentSlotGroup.HAND;
    }

    /** Works for any item, modded or not, by looking at which attributes it grants. Our own modifiers are ignored. */
    public static Cls classify(List<ItemAttributeModifiers.Entry> entries) {
        EquipmentSlotGroup weapon = null;
        for (ItemAttributeModifiers.Entry e : entries) {
            if (e.modifier().id().getNamespace().equals(ReforgedLeveling.ID)) continue;
            var attr = e.attribute().value();
            if (attr == Attributes.ARMOR.value() && armorGroup(e.slot())) {
                return new Cls(Kind.ARMOR, e.slot());
            }
            if (attr == Attributes.ATTACK_DAMAGE.value() && weaponGroup(e.slot()) && weapon == null) {
                weapon = e.slot();
            }
        }
        return weapon == null ? null : new Cls(Kind.WEAPON, weapon);
    }

    public static Cls classify(ItemStack s) {
        if (s.isEmpty() || s.getMaxStackSize() != 1) return null;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        try {
            if (Cfg.BLACKLIST.get().contains(id)) return null;
        } catch (Exception ignored) {
        }
        return classify(s.getAttributeModifiers().modifiers());
    }

    public static String roll(Kind kind, RandomSource r, String exclude, boolean allowNone) {
        if (allowNone && r.nextDouble() < Cfg.NO_MOD_CHANCE.get()) return "none";
        int total = 0;
        for (Def d : ALL) if (d.kind() == kind && !d.id().equals(exclude)) total += d.weight();
        int x = r.nextInt(Math.max(1, total));
        for (Def d : ALL) {
            if (d.kind() != kind || d.id().equals(exclude)) continue;
            x -= d.weight();
            if (x < 0) {
                // Terraria's initial-roll mercy rule suppresses most bad weapon prefixes.
                // Reforging (allowNone=false) can still roll every prefix.
                if (allowNone && kind == Kind.WEAPON
                        && INITIAL_BAD_WEAPON_PREFIXES.contains(d.id())
                        && r.nextDouble() < (2.0 / 3.0)) return "none";
                return d.id();
            }
        }
        return "none";
    }

    public static int need(int level) {
        return (int) Math.max(1, Math.round(Cfg.XP_BASE.get() * Math.pow(level + 1, 1.4)));
    }

    public static ModData addXp(ModData d, int amount) {
        int lvl = d.level();
        int xp = d.xp() + Math.max(0, amount);
        int max = Cfg.MAX_LEVEL.get();
        while (lvl < max && xp >= need(lvl)) {
            xp -= need(lvl);
            lvl++;
        }
        if (lvl >= max) xp = 0;
        return new ModData(d.prefix(), lvl, xp, d.rr());
    }

    private Mods() {}
}
