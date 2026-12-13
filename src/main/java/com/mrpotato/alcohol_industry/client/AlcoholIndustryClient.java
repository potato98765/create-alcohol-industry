package com.mrpotato.alcohol_industry.client;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.fluid.AlcoholFluid;
import com.mrpotato.alcohol_industry.fluid.GenericAlcoholFluidType;
import com.mrpotato.alcohol_industry.registry.ModFluids;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@Mod(value = AlcoholIndustry.MOD_ID, dist = Dist.CLIENT)
public class AlcoholIndustryClient {

    public AlcoholIndustryClient(IEventBus modEventBus) {
        modEventBus.addListener(AlcoholIndustryClient::registerClientExtensions);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        for (AlcoholFluid fluid : ModFluids.all()) {
            GenericAlcoholFluidType type = fluid.type().get();
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return type.getStillTexture();
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return type.getFlowingTexture();
                }

                @Override
                public ResourceLocation getOverlayTexture() {
                    return type.getStillTexture();
                }

                @Override
                public int getTintColor() {
                    return type.getTintColor();
                }
            }, type);
        }
    }
}
