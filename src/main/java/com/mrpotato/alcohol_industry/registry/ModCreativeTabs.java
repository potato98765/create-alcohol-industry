package com.mrpotato.alcohol_industry.registry;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.fluid.AlcoholFluid;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AlcoholIndustry.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ALCOHOL_INDUSTRY_TAB =
        CREATIVE_MODE_TABS.register("alcohol_industry", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.alcohol_industry"))
            .icon(() -> new ItemStack(ModItems.ALCOHOL_BOILER_ITEM.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.ALCOHOL_BOILER_ITEM.get());
                output.accept(ModItems.FERMENTATION_BARREL_ITEM.get());
                output.accept(ModItems.JUICE_PRESS_ITEM.get());

                output.accept(ModItems.GLASS_TUBE.get());
                output.accept(ModItems.TEMPERATURE_CONTROLLER.get());

                for (AlcoholFluid fluid : ModFluids.all()) {
                    output.accept(fluid.bucket().get());
                }

                output.accept(ModItems.ALCOHOL_BASE_BOTTLE.get());
                output.accept(ModItems.BEER_BOTTLE.get());
                output.accept(ModItems.VODKA_BOTTLE.get());
                output.accept(ModItems.WHISKEY_BOTTLE.get());
                output.accept(ModItems.TEQUILA_BOTTLE.get());
                output.accept(ModItems.RUM_BOTTLE.get());
                output.accept(ModItems.CIDER_BOTTLE.get());
                output.accept(ModItems.APPLE_WINE_BOTTLE.get());
            })
            .build());

    private ModCreativeTabs() {
    }
}
