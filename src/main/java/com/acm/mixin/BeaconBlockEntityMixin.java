package com.acm.mixin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin {
    @Shadow
    @Final
    @Mutable
    private static List<List<Holder<MobEffect>>> BEACON_EFFECTS;

    @Shadow
    @Final
    @Mutable
    private static Set<Holder<MobEffect>> VALID_EFFECTS;

    @ModifyConstant(
        method = "updateBase",
        constant = @Constant(intValue = 4)
    )
    private static int acm$allowAdditionalBeaconLayers(int vanillaMaximumLevel) {
        // Continue scanning until the world height stops the beacon naturally.
        return Integer.MAX_VALUE;
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void acm$addSaturationBeaconEffect(CallbackInfo callbackInfo) {
        List<List<Holder<MobEffect>>> effectsByLevel = new ArrayList<>(BEACON_EFFECTS);
        List<Holder<MobEffect>> tierThreeEffects = new ArrayList<>(effectsByLevel.get(2));
        tierThreeEffects.add(MobEffects.SATURATION);
        effectsByLevel.set(2, List.copyOf(tierThreeEffects));
        BEACON_EFFECTS = List.copyOf(effectsByLevel);

        Set<Holder<MobEffect>> effects = new HashSet<>(VALID_EFFECTS);
        effects.add(MobEffects.SATURATION);
        VALID_EFFECTS = Set.copyOf(effects);
    }

    @ModifyArgs(
        method = "applyEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/effect/MobEffectInstance;<init>(Lnet/minecraft/core/Holder;IIZZ)V",
            ordinal = 1
        )
    )
    private static void acm$makeSaturationSecondaryLevelTwo(Args args) {
        if (args.get(0).equals(MobEffects.SATURATION)) {
            args.set(2, 1);
        }
    }
}
