package com.enderdevelopment.sukunatransform;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod("sukunatransform")
public final class SukunaTransformMod {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SukunaTransform.MOD_ID);

    /** The Cursed Finger: edible, always edible, low nutrition. */
    public static final RegistryObject<Item> CURSED_FINGER = ITEMS.register("cursed_finger",
            () -> new CursedFingerItem(new Item.Properties()
                    .setId(ITEMS.key("cursed_finger"))
                    .stacksTo(16)
                    .rarity(Rarity.EPIC)
                    .food(new FoodProperties(1, 0.2F, true))));

    public SukunaTransformMod(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModBusGroup());
        BuildCreativeModeTabContentsEvent.BUS.addListener(SukunaTransformMod::addCreative);
        RegisterCommandsEvent.BUS.addListener(SukunaTransformMod::onRegisterCommands);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(SukunaTransformMod::onPlayerJoin);
        LivingEvent.LivingEntityUseItemEvent.Finish.BUS.addListener(SukunaTransformMod::onFinishEating);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(CURSED_FINGER);
        }
    }

    /** When the finger is fully eaten, the cutscene begins. */
    private static void onFinishEating(LivingEvent.LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player
                && event.getItem().is(CURSED_FINGER.get())
                && !TransformManager.isTransforming(player.getUUID())) {
            CutsceneHandler.start(player);
            TransformTracker.beginTracking(player);
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("sukuna")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayer();
                    if (player != null && !TransformManager.isTransforming(player.getUUID())) {
                        CutsceneHandler.start(player);
                        TransformTracker.beginTracking(player);
                    }
                    return Command.SINGLE_SUCCESS;
                }));
    }

    private static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.sendSystemMessage(Component.literal(
                    "Eat the Cursed Finger of Sukuna to begin the transformation..."));
        }
    }
}
