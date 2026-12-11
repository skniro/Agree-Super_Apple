package com.skniro.agree.event;

import com.mojang.serialization.MapCodec;
import com.skniro.agree.Agree;
import com.skniro.agree.block.init.LeafCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class GoldenAppleDispenserBehaviors {

    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DISPENSE_BEHAVIOR_TYPES =
            DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, Agree.MOD_ID);

    public static final Supplier<MapCodec<ShearLeafCropDispenseBehavior>> SHEAR_LEAF_CROP =
            DISPENSE_BEHAVIOR_TYPES.register("shear_leaf_crop", () -> ShearLeafCropDispenseBehavior.MAP_CODEC);

    public static void register(IEventBus modEventBus) {
        DISPENSE_BEHAVIOR_TYPES.register(modEventBus);
    }

    public static final class ShearLeafCropDispenseBehavior implements DispenseBehavior {
        public static final ShearLeafCropDispenseBehavior INSTANCE = new ShearLeafCropDispenseBehavior();
        public static final MapCodec<ShearLeafCropDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public MapCodec<? extends DispenseBehavior> codec() {
            return MAP_CODEC;
        }

        private ShearLeafCropDispenseBehavior() {
        }

        @Override
        public DispenseBehavior.DispenseResult execute(BlockSource pointer, ItemStack stack) {
            ServerLevel serverWorld = pointer.level();
            BlockPos blockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));

            if (tryShearBlock(serverWorld, blockPos)) {
                stack.hurtAndBreak(1, serverWorld, null, item -> {});
                return DispenseBehavior.DispenseResult.success(stack);
            }

            return DispenseBehavior.DispenseResult.failure();
        }

        private static boolean tryShearBlock(ServerLevel world, BlockPos pos) {
            BlockState state = world.getBlockState(pos);
            ItemStack stack = ItemStack.EMPTY;
            if (state.getBlock() instanceof LeafCropBlock leafCrop) {
                int age = state.getValue(LeafCropBlock.AGE);
                if (age > 1) {
                    world.playSound(null, pos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
                    Block.popResource(world, pos, new ItemStack(leafCrop.fruitItem.get(), 1));
                    BlockState newState = state.setValue(LeafCropBlock.AGE, 1);
                    world.setBlock(pos, newState, 2);
                    world.gameEvent(null, GameEvent.SHEAR, pos);
                    stack.hurtAndBreak(1, world, null, (item) -> {});
                    return true;
                }
            }
            return false;
        }
    }
}
