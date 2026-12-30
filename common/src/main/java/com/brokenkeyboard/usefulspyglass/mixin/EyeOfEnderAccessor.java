package com.brokenkeyboard.usefulspyglass.mixin;

import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EyeOfEnder.class)
public interface EyeOfEnderAccessor {

    @Accessor
    void setTarget(Vec3 target);

    @Accessor
    void setLife(int life);

    @Accessor
    void setSurviveAfterDeath(boolean surviveAfterDeath);

    @Accessor
    int getLife();
}
