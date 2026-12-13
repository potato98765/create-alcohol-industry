package com.mrpotato.alcohol_industry.fluid;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public class ProcessingFluidHandler implements IFluidHandler {

    @Nullable
    private final IFluidHandler input;
    private final IFluidHandler output;

    public ProcessingFluidHandler(@Nullable IFluidHandler input, IFluidHandler output) {
        this.input = input;
        this.output = output;
    }

    private int inputTanks() {
        return input == null ? 0 : input.getTanks();
    }

    @Override
    public int getTanks() {
        return inputTanks() + output.getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        int inputTanks = inputTanks();
        return tank < inputTanks ? input.getFluidInTank(tank) : output.getFluidInTank(tank - inputTanks);
    }

    @Override
    public int getTankCapacity(int tank) {
        int inputTanks = inputTanks();
        return tank < inputTanks ? input.getTankCapacity(tank) : output.getTankCapacity(tank - inputTanks);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return tank < inputTanks() && input.isFluidValid(tank, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return input == null ? 0 : input.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return output.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return output.drain(maxDrain, action);
    }
}
