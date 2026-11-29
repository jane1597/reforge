package com.reforgedleveling;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ReforgedLeveling.ID)
public class ReforgedLeveling {
    public static final String ID = "reforgedleveling";

    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ModData>> DATA =
            COMPONENTS.registerComponentType("data", b -> b.persistent(ModData.CODEC).networkSynchronized(ModData.STREAM));

    public static final DeferredItem<Item> STONE =
            ITEMS.registerSimpleItem("reforge_stone", new Item.Properties().rarity(Rarity.UNCOMMON));

    public ReforgedLeveling(IEventBus bus, ModContainer container) {
        COMPONENTS.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::tab);
        container.registerConfig(ModConfig.Type.COMMON, Cfg.SPEC);
        NeoForge.EVENT_BUS.register(Events.class);
    }

    private void tab(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            e.accept(STONE.get());
        }
    }
}
