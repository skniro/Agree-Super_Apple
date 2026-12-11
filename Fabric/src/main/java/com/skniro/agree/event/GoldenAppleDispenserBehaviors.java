package com.skniro.agree.event;


import com.mojang.serialization.MapCodec;
import com.skniro.agree.Agree;
import com.skniro.agree.block.init.LeafCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BlockSource;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class GoldenAppleDispenserBehaviors {

    public static final Identifier SHEAR_LEAF_CROP_ID =
            Identifier.fromNamespaceAndPath(Agree.MOD_ID, "shear_leaf_crop");

    public static void register() {
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, SHEAR_LEAF_CROP_ID, ShearLeafCropDispenseBehavior.MAP_CODEC);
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
            BlockState blockState = world.getBlockState(pos);
            if (blockState.getBlock() instanceof LeafCropBlock leafCrop) {
                int age = blockState.getValue(LeafCropBlock.AGE);
                if (age > 1) {
                    world.playSound((Entity)null, pos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
                    ItemStack drop = new ItemStack(leafCrop.fruitItem, 1);
                    Block.popResource(world, pos, drop);
                    BlockState newState = blockState.setValue(LeafCropBlock.AGE, 1);
                    world.setBlock(pos, newState, 2);
                    world.gameEvent((Entity)null, GameEvent.SHEAR, pos);
                    return true;
                }
            }

            return false;
        }
    }
}