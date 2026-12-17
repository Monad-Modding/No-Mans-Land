package com.farcr.nomansland.common.mixin.client.integration;

import com.farcr.nomansland.common.block.pots.PotBlock;
import com.farcr.nomansland.common.mixin.plugin.annotation.IfModPresent;
import com.farcr.nomansland.common.registry.items.NMLDataComponents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tschipp.carryon.client.render.CarriedObjectRender;
import tschipp.carryon.common.carry.CarryOnDataManager;

@IfModPresent("carryon")
@Mixin(CarriedObjectRender.class)
public abstract class CarriedObjectRenderMixin {

    @ModifyExpressionValue(method = {"drawFirstPersonBlock", "drawThirdPerson"}, at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack nml$setPotVariant(ItemStack stack, @Local Player player) {
        if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof PotBlock) {
            CompoundTag tile = CarryOnDataManager.getCarryData(player).getNbt().getCompound("tile");

            if (tile.contains("Variant")) {
                stack.set(NMLDataComponents.POT_VARIANT, ResourceLocation.parse(tile.getString("Variant")));
            }
        }

        return stack;
    }
}
