package com.reforgedleveling;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import java.util.ArrayList;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class Events {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    /** Armor XP waits here and is written to the items every 10 seconds, so the equip sound doesn't spam. */
    private static final Map<UUID, int[]> PENDING = new HashMap<>();

    private Events() {}

    // ------------------------------------------------------------------ stats

    private static ResourceLocation id(String attr, EquipmentSlotGroup g) {
        return ResourceLocation.fromNamespaceAndPath(ReforgedLeveling.ID, "m_" + attr + "_" + g.getSerializedName());
    }

    private static void add(ItemAttributeModifierEvent e, Holder<Attribute> attr, String name, double amount,
                            AttributeModifier.Operation op, EquipmentSlotGroup g) {
        if (Math.abs(amount) < 1.0e-9) return;
        e.addModifier(attr, new AttributeModifier(id(name, g), amount, op), g);
    }

    /** The item's own base value of an attribute, so level bonuses are a percent of this item's stat. */
    private static double base(ItemAttributeModifierEvent e, Holder<Attribute> attr) {
        double sum = 0;
        for (var en : e.getModifiers()) {
            if (en.modifier().id().getNamespace().equals(ReforgedLeveling.ID)) continue;
            if (en.attribute().value() == attr.value() && en.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                sum += en.modifier().amount();
            }
        }
        return sum;
    }

    private static double factor(int level, double rate) {
        if (level <= 0) return 0;
        return Cfg.COMPOUND.get() ? Math.pow(1.0 + rate, level) - 1.0 : level * rate;
    }

    /** Fastest mining speed of a tool item (0 if it isn't a tool). Works for modded tools. */
    private static double toolSpeed(ItemStack s) {
        var tool = s.get(net.minecraft.core.component.DataComponents.TOOL);
        if (tool == null) return 0;
        double best = 0;
        for (var r : tool.rules()) {
            if (r.speed().isPresent()) best = Math.max(best, r.speed().get());
        }
        return best;
    }

    @SubscribeEvent
    public static void attributes(ItemAttributeModifierEvent e) {
        ModData d = e.getItemStack().get(ReforgedLeveling.DATA.get());
        if (d == null) return;
        Mods.Cls c = Mods.classify(e.getModifiers());
        if (c == null) return;
        boolean mods = Cfg.MODIFIERS.get();
        boolean lvl = Cfg.LEVELING.get();
        Mods.Def def = mods ? Mods.find(d.prefix(), c.kind()) : null;
        int level = lvl ? d.level() : 0;
        EquipmentSlotGroup g = c.group();
        AttributeModifier.Operation mul = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        AttributeModifier.Operation addv = AttributeModifier.Operation.ADD_VALUE;
        if (c.kind() == Mods.Kind.WEAPON) {
            add(e, Attributes.ATTACK_DAMAGE, "damage", (def == null ? 0 : def.dmg()), mul, g);
            // Each level adds this % of the weapon's own damage (as shown in its tooltip: base + the player's 1).
            add(e, Attributes.ATTACK_DAMAGE, "level_damage", factor(level, Cfg.DAMAGE_PER_LEVEL.get()) * (base(e, Attributes.ATTACK_DAMAGE) + 1.0), addv, g);
            double toolSpeed = toolSpeed(e.getItemStack());
            if (toolSpeed > 0) add(e, Attributes.MINING_EFFICIENCY, "level_mining", factor(level, Cfg.MINING_PER_LEVEL.get()) * toolSpeed, addv, g);
            if (def != null) {
                add(e, Attributes.ATTACK_SPEED, "speed", def.spd(), mul, g);
                add(e, Attributes.ATTACK_KNOCKBACK, "knockback", def.kb(), addv, g);
                add(e, Attributes.ENTITY_INTERACTION_RANGE, "reach", def.reach(), addv, g);
            }
        } else {
            add(e, Attributes.ARMOR, "armor", (def == null ? 0 : def.armor()) + factor(level, Cfg.ARMOR_PER_LEVEL.get()) * base(e, Attributes.ARMOR), addv, g);
            add(e, Attributes.ARMOR_TOUGHNESS, "toughness", (def == null ? 0 : def.tough()) + factor(level, Cfg.TOUGHNESS_PER_LEVEL.get()) * base(e, Attributes.ARMOR_TOUGHNESS), addv, g);
            if (def != null) {
                add(e, Attributes.MAX_HEALTH, "health", def.hp(), addv, g);
                add(e, Attributes.MOVEMENT_SPEED, "move", def.move(), mul, g);
                add(e, Attributes.KNOCKBACK_RESISTANCE, "kbres", def.kbres(), addv, g);
                add(e, Attributes.LUCK, "luck", def.luck(), addv, g);
            }
        }
    }

    // ---------------------------------------------------------------- tooltip

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void tooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        ModData d = s.get(ReforgedLeveling.DATA.get());
        if (d == null || e.getToolTip().isEmpty()) return;
        Mods.Cls c = Mods.classify(s.getAttributeModifiers().modifiers());
        if (c == null) return;
        var tip = e.getToolTip();
        int at = 1;
        Mods.Def def = Cfg.MODIFIERS.get() ? Mods.find(d.prefix(), c.kind()) : null;
        if (def != null) {
            tip.set(0, Component.literal(def.name() + " ").withStyle(def.color()).append(tip.get(0)));
            if (c.kind() == Mods.Kind.WEAPON && def.crit() != 0) {
                double pct = def.crit() * 100;
                tip.add(at++, Component.literal((pct > 0 ? "+" : "") + trim(pct) + "% Critical Chance")
                        .withStyle(pct > 0 ? ChatFormatting.BLUE : ChatFormatting.RED));
            }
        }
        if (Cfg.LEVELING.get()) {
            int max = Cfg.MAX_LEVEL.get();
            String line = d.level() >= max
                    ? "Level " + d.level() + " (MAX)"
                    : "Level " + d.level() + "  " + d.xp() + "/" + Mods.need(d.level()) + " XP";
            tip.add(at, Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
    }

    private static String trim(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.format("%.1f", v);
    }

    // ------------------------------------------------------- auto roll / flush

    @SubscribeEvent
    public static void playerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        int t = p.tickCount;
        if (t % 20 == 3 && Cfg.MODIFIERS.get() && Cfg.AUTO_ROLL.get()) {
            var inv = p.getInventory();
            RandomSource r = p.getRandom();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (s.isEmpty() || s.has(ReforgedLeveling.DATA.get())) continue;
                Mods.Cls c = Mods.classify(s);
                if (c == null) continue;
                s.set(ReforgedLeveling.DATA.get(), new ModData(Mods.roll(c.kind(), r, "", true), 0, 0, 0));
            }
        }
        if (t % 200 == 7) flush(p);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            flush(p);
            PENDING.remove(p.getUUID());
        }
    }

    private static void flush(ServerPlayer p) {
        int[] pend = PENDING.get(p.getUUID());
        if (pend == null) return;
        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            if (pend[i] <= 0) continue;
            ItemStack s = p.getItemBySlot(ARMOR_SLOTS[i]);
            int amt = pend[i];
            pend[i] = 0;
            giveXp(p, s, amt);
        }
    }

    // --------------------------------------------------------------- leveling

    private static void giveXp(ServerPlayer p, ItemStack s, int amount) {
        if (!Cfg.LEVELING.get() || s.isEmpty() || amount <= 0) return;
        ModData d = s.get(ReforgedLeveling.DATA.get());
        if (d == null) return;
        ModData n = Mods.addXp(d, amount);
        s.set(ReforgedLeveling.DATA.get(), n);
        if (n.level() > d.level()) {
            scaleEnchants(s, d.level(), n.level());
            p.displayClientMessage(Component.literal(s.getHoverName().getString() + " reached level " + n.level() + "!")
                    .withStyle(ChatFormatting.YELLOW), true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.5f);
        }
    }


    /**
     * Milestone k (every N levels): enchantment levels go x2 at the first, then x3/2, x4/3 ...
     * so the total is original x(k+1): Looting III -> VI -> IX -> XII. Works on any enchantment, modded included.
     */
    public static void scaleEnchants(ItemStack s, int from, int to) {
        if (!Cfg.ENCHANT_SCALING.get()) return;
        int every = Cfg.ENCHANT_EVERY.get();
        int cap = Cfg.ENCHANT_CAP.get();
        for (int k = from / every + 1; k <= to / every; k++) {
            final int step = k;
            EnchantmentHelper.updateEnchantments(s, m -> {
                for (Holder<Enchantment> h : new ArrayList<>(m.keySet())) {
                    String id = h.unwrapKey().map(key -> key.location().toString()).orElse("");
                    if (Cfg.ENCHANT_BLACKLIST.get().contains(id)) continue;
                    int cur = m.getLevel(h);
                    if (h.value().getMaxLevel() <= 1) continue; // Mending, Silk Touch... nothing to scale
                    int next = (int) Math.round(cur * (step + 1) / (double) step);
                    m.set(h, Math.min(Math.max(next, cur), Math.max(cap, cur)));
                }
            });
        }
    }

    private static boolean isWeapon(ItemStack s) {
        Mods.Cls c = Mods.classify(s);
        return c != null && c.kind() == Mods.Kind.WEAPON && s.has(ReforgedLeveling.DATA.get());
    }

    @SubscribeEvent
    public static void damaged(LivingDamageEvent.Post e) {
        float dmg = e.getNewDamage();
        if (dmg <= 0) return;
        if (e.getSource().getEntity() instanceof ServerPlayer p && e.getSource().getDirectEntity() == p) {
            ItemStack s = p.getMainHandItem();
            if (isWeapon(s)) giveXp(p, s, Math.max(1, Math.round(dmg * Cfg.XP_PER_DAMAGE.get().floatValue())));
        }
        if (e.getEntity() instanceof ServerPlayer v && Cfg.LEVELING.get()) {
            int[] pend = PENDING.computeIfAbsent(v.getUUID(), k -> new int[4]);
            int amt = Math.max(1, Math.round(dmg * Cfg.ARMOR_XP_PER_DAMAGE.get().floatValue()));
            for (int i = 0; i < ARMOR_SLOTS.length; i++) {
                ItemStack s = v.getItemBySlot(ARMOR_SLOTS[i]);
                Mods.Cls c = Mods.classify(s);
                if (c != null && c.kind() == Mods.Kind.ARMOR && s.has(ReforgedLeveling.DATA.get())) pend[i] += amt;
            }
        }
    }

    @SubscribeEvent
    public static void killed(LivingDeathEvent e) {
        if (e.getSource().getEntity() instanceof ServerPlayer p) {
            ItemStack s = p.getMainHandItem();
            if (isWeapon(s)) {
                int amt = Math.round(e.getEntity().getMaxHealth() * Cfg.KILL_XP_PER_HEALTH.get().floatValue());
                giveXp(p, s, Math.max(1, amt));
            }
        }
    }

    // ------------------------------------------------------------------- crit

    @SubscribeEvent
    public static void crit(LivingIncomingDamageEvent e) {
        if (!Cfg.MODIFIERS.get()) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getSource().getDirectEntity() != p) return;
        ItemStack s = p.getMainHandItem();
        ModData d = s.get(ReforgedLeveling.DATA.get());
        if (d == null) return;
        Mods.Def def = Mods.find(d.prefix(), Mods.Kind.WEAPON);
        if (def == null || def.crit() <= 0) return;
        if (p.getRandom().nextDouble() < def.crit()) {
            e.setAmount(e.getAmount() * 1.5f);
            p.crit(e.getEntity());
        }
    }

    // ---------------------------------------------------------------- reforge

    @SubscribeEvent
    public static void anvil(AnvilUpdateEvent e) {
        ItemStack left = e.getLeft();
        ItemStack right = e.getRight();
        if (!Cfg.MODIFIERS.get() || !right.is(ReforgedLeveling.STONE.get())) return;
        if (left.isEmpty() || left.getCount() != 1) return;
        Mods.Cls c = Mods.classify(left);
        if (c == null) return;
        ModData old = left.get(ReforgedLeveling.DATA.get());
        if (old == null) old = new ModData("none", 0, 0, 0);
        // Seeded by the item and its reforge counter, so re-opening the anvil can't fish for a better roll.
        String itemId = BuiltInRegistries.ITEM.getKey(left.getItem()).toString();
        RandomSource r = RandomSource.create(itemId.hashCode() * 31L + old.rr() * 7919L + old.prefix().hashCode());
        String next = Mods.roll(c.kind(), r, old.prefix(), false);
        ItemStack out = left.copy();
        out.set(ReforgedLeveling.DATA.get(), new ModData(next, old.level(), old.xp(), old.rr() + 1));
        e.setOutput(out);
        e.setCost(Math.max(1, Cfg.REFORGE_COST.get()));
        e.setMaterialCost(1);
    }

    // --------------------------------------------------------------- commands

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("reforgedleveling")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("reroll").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    ItemStack s = p.getMainHandItem();
                    Mods.Cls c = Mods.classify(s);
                    if (c == null) return fail(ctx.getSource(), "Hold a weapon or armor piece.");
                    ModData d = s.getOrDefault(ReforgedLeveling.DATA.get(), new ModData("none", 0, 0, 0));
                    s.set(ReforgedLeveling.DATA.get(), d.withPrefix(Mods.roll(c.kind(), p.getRandom(), d.prefix(), false)));
                    return ok(ctx.getSource(), "Rerolled.");
                }))
                .then(Commands.literal("set").then(Commands.argument("name", StringArgumentType.word())
                        .suggests((ctx, b) -> SharedSuggestionProvider.suggest(
                                Mods.ALL.stream().map(Mods.Def::id).toList(), b))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            ItemStack s = p.getMainHandItem();
                            Mods.Cls c = Mods.classify(s);
                            if (c == null) return fail(ctx.getSource(), "Hold a weapon or armor piece.");
                            String n = StringArgumentType.getString(ctx, "name");
                            if (!n.equals("none") && Mods.find(n, c.kind()) == null)
                                return fail(ctx.getSource(), "That modifier doesn't exist for this item type.");
                            ModData d = s.getOrDefault(ReforgedLeveling.DATA.get(), new ModData("none", 0, 0, 0));
                            s.set(ReforgedLeveling.DATA.get(), d.withPrefix(n));
                            return ok(ctx.getSource(), "Set to " + n + ".");
                        })))
                .then(Commands.literal("level").then(Commands.argument("n", IntegerArgumentType.integer(0, 1000))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            ItemStack s = p.getMainHandItem();
                            if (Mods.classify(s) == null) return fail(ctx.getSource(), "Hold a weapon or armor piece.");
                            int n = Math.min(IntegerArgumentType.getInteger(ctx, "n"), Cfg.MAX_LEVEL.get());
                            ModData d = s.getOrDefault(ReforgedLeveling.DATA.get(), new ModData("none", 0, 0, 0));
                            s.set(ReforgedLeveling.DATA.get(), new ModData(d.prefix(), n, 0, d.rr()));
                            return ok(ctx.getSource(), "Level set to " + n + ".");
                        })))
                .then(Commands.literal("list").executes(ctx -> {
                    StringBuilder sb = new StringBuilder();
                    for (Mods.Def d : Mods.ALL) sb.append(d.id()).append(d.kind() == Mods.Kind.ARMOR ? "(a) " : "(w) ");
                    return ok(ctx.getSource(), sb.toString());
                })));
    }

    private static int ok(CommandSourceStack s, String m) {
        s.sendSuccess(() -> Component.literal(m), false);
        return 1;
    }

    private static int fail(CommandSourceStack s, String m) {
        s.sendFailure(Component.literal(m));
        return 0;
    }
}
