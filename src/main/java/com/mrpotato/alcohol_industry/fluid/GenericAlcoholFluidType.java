package com.mrpotato.alcohol_industry.fluid;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;

public class GenericAlcoholFluidType extends FluidType {

    private final ResourceLocation stillTexture;
    private final ResourceLocation flowingTexture;
    private final int tintColor;

    public GenericAlcoholFluidType(String textureBase, int tintColor, int density, int viscosity, int temperature) {
        super(Properties.create()
            .density(density)
            .viscosity(viscosity)
            .temperature(temperature)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));
        this.stillTexture = AlcoholIndustry.id("block/" + textureBase + "_still");
        this.flowingTexture = AlcoholIndustry.id("block/" + textureBase + "_flow");
        this.tintColor = tintColor;
    }

    public ResourceLocation getStillTexture() {
        return stillTexture;
    }

    public ResourceLocation getFlowingTexture() {
        return flowingTexture;
    }

    public int getTintColor() {
        return tintColor;
    }
}
