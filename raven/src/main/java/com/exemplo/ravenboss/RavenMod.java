package com.exemplo.ravenboss;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(RavenMod.MODID)
public class RavenMod {
    public static final String MODID = "ravenboss";

    private static final DeferredRegister<EntityType<?>> ENTIDADES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<EntityType<RavenBoss>> RAVEN = ENTIDADES.register("raven_boss",
            () -> EntityType.Builder.<RavenBoss>of(RavenBoss::new, MobCategory.MONSTER)
                    .sized(1.1F, 3.0F).clientTrackingRange(10).build("raven_boss"));
    public static final RegistryObject<Item> OVO = ITENS.register("raven_boss_spawn_egg",
            () -> new ForgeSpawnEggItem(RAVEN, 0x1A1024, 0xD040FF, new Item.Properties()));

    public RavenMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTIDADES.register(bus);
        ITENS.register(bus);
        Rede.registrar();
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(RAVEN.get(), RavenBoss.atributos().build()));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) e.accept(OVO);
        });
    }
}
