package com.mrpotato.alcohol_industry.registry;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.item.AlcoholBottleItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(BuiltInRegistries.ITEM, AlcoholIndustry.MOD_ID);

    public static final DeferredHolder<Item, AlcoholBottleItem> ALCOHOL_BASE_BOTTLE = registerDrink("alcohol_base", () -> List.of(
        new MobEffectInstance(MobEffects.CONFUSION, 200, 0),
        new MobEffectInstance(MobEffects.POISON, 100, 0)
    ));

    public static final DeferredHolder<Item, AlcoholBottleItem> BEER_BOTTLE = registerDrink("beer", () -> List.of(
        new MobEffectInstance(MobEffects.CONFUSION, 200, 0),
        new MobEffectInstance(MobEffects.REGENERATION, 200, 0)
    ));

    public static final DeferredHolder<Item, AlcoholBottleItem> VODKA_BOTTLE = registerDrink("vodka", () -> List.of(
        new MobEffectInstance(MobEffects.CONFUSION, 400, 1),
        new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 0),
        new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0)
    ));

    public static final DeferredHolder<Item, AlcoholBottleItem> WHISKEY_BOTTLE = registerDrink("whiskey", () -> List.of(
        new MobEffectInstance(MobEffects.CONFUSION, 300, 1),
        new MobEffectInstance(MobEffects.ABSORPTION, 1200, 0),
        new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 900, 0)
    ));

    public static final DeferredHolder<Item, AlcoholBottleItem> TEQUILA_BOTTLE = registerDrink("tequila", () -> List.of(
        new MobEffectInstance(MobEffects.CONFUSION, 200, 2),
        new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 1),
        new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 0)
    ));

    public static final DeferredHolder<Item, AlcoholBottleItem> RUM_BOTTLE = registerDrink("rum", () -> List.of(
        new MobEffectInstance(MobEffects.CONFUSION, 300, 1),
        new MobEffectInstance(MobEffects.WATER_BREATHING, 1200, 0),
        new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0)
    ));

    public static final DeferredHolder<Item, AlcoholBottleItem> CIDER_BOTTLE = registerDrink("cider", () -> List.of(
        new MobEffectInstance(MobEffects.CONFUSION, 100, 0),
        new MobEffectInstance(MobEffects.SATURATION, 10, 1),
        new MobEffectInstance(MobEffects.HEAL, 1, 0)
    ));

    public static final DeferredHolder<Item, AlcoholBottleItem> APPLE_WINE_BOTTLE = registerDrink("apple_wine", () -> List.of(
        new MobEffectInstance(MobEffects.CONFUSION, 200, 0),
        new MobEffectInstance(MobEffects.REGENERATION, 300, 1),
        new MobEffectInstance(MobEffects.SATURATION, 20, 0)
    ));

    public static final DeferredHolder<Item, Item> GLASS_TUBE =
        ITEMS.register("glass_tube", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> TEMPERATURE_CONTROLLER =
        ITEMS.register("temperature_controller", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ALCOHOL_BOILER_ITEM =
        ITEMS.register("alcohol_boiler", () -> new BlockItem(ModBlocks.ALCOHOL_BOILER.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> FERMENTATION_BARREL_ITEM =
        ITEMS.register("fermentation_barrel", () -> new BlockItem(ModBlocks.FERMENTATION_BARREL.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> JUICE_PRESS_ITEM =
        ITEMS.register("juice_press", () -> new BlockItem(ModBlocks.JUICE_PRESS.get(), new Item.Properties()));

    private ModItems() {
    }

    private static DeferredHolder<Item, AlcoholBottleItem> registerDrink(String name, Supplier<List<MobEffectInstance>> effects) {
        return ITEMS.register(name, () -> {
            FoodProperties.Builder food = new FoodProperties.Builder()
                .nutrition(0)
                .saturationModifier(0.0F)
                .alwaysEdible();
            for (MobEffectInstance effect : effects.get()) {
                food.effect(() -> new MobEffectInstance(effect), 1.0F);
            }
            return new AlcoholBottleItem(new Item.Properties().stacksTo(16).food(food.build()));
        });
    }
}
