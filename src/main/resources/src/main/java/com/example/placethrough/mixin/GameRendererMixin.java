package com.example.placethrough.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Predicate;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Shadow @Final private Minecraft minecraft;

    @Redirect(
        method = "pick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"
        )
    )
    private EntityHitResult ignoreAllEntitiesForBlockPlacement(
        Entity cameraEntity,
        Vec3 startVec,
        Vec3 endVec,
        AABB boundingBox,
        Predicate<Entity> filter,
        double maxDistance
    ) {
        if (isHoldingAnyBlock()) {
            return null;
        }
        return ProjectileUtil.getEntityHitResult(cameraEntity, startVec, endVec, boundingBox, filter, maxDistance);
    }

    @Unique
    private boolean isHoldingAnyBlock() {
        if (this.minecraft.player == null) {
            return false;
        }
        return isBlockItem(this.minecraft.player.getMainHandItem())
            || isBlockItem(this.minecraft.player.getOffhandItem());
    }

    @Unique
    private boolean isBlockItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }
          }
