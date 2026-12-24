package com.restonic4.citadel.mixin.worldwrap.wrapping;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.restonic4.citadel.core.worldwrap.wrapping.BrainOwner;
import com.restonic4.citadel.core.worldwrap.wrapping.MemoryFrame;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.Objects;
import java.util.Optional;

/**
 * Remembered positions are read in the frame of the mob that remembers them (see {@link MemoryFrame}).
 * Writes are left alone, they come from behaviors that already work in the mob's frame, and a read puts any stored copy back near the mob.
 */
@Mixin(Brain.class)
public abstract class BrainMixin implements BrainOwner {
    @Unique private LivingEntity citadel$owner;

    @Override
    public void citadel$bindOwner(LivingEntity owner) {
        this.citadel$owner = owner;
    }

    /** The read used by entity code and sensors. */
    @WrapMethod(method = "getMemory(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;)Ljava/util/Optional;")
    private <U> Optional<U> citadel$memoryInOwnerFrame(MemoryModuleType<U> type, Operation<Optional<U>> original) {
        Optional<U> value = original.call(type);
        return this.citadel$owner == null ? value : value.map(stored -> MemoryFrame.toOwnerFrame(stored, this.citadel$owner));
    }

    /**
     * The read used by declarative behaviors ({@code BehaviorBuilder})
     * null means the memory is not registered.
     * */
    @WrapMethod(method = "getMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;)Ljava/util/Optional;")
    private <U> Optional<U> citadel$internalMemoryInOwnerFrame(MemoryModuleType<U> type, Operation<Optional<U>> original) {
        Optional<U> value = original.call(type);
        return value == null || this.citadel$owner == null ? value : value.map(stored -> MemoryFrame.toOwnerFrame(stored, this.citadel$owner));
    }

    /** The value a behavior compares with was read in the owner's frame, so the stored one has to be too. */
    @WrapMethod(method = "isMemoryValue(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;)Z")
    private <U> boolean citadel$memoryValueInOwnerFrame(MemoryModuleType<U> memoryType, U value, Operation<Boolean> original) {
        if (original.call(memoryType, value)) return true;
        if (this.citadel$owner == null) return false;

        Optional<U> stored = ((Brain<?>) (Object) this).getMemoryInternal(memoryType);
        return stored != null && stored.isPresent() && Objects.equals(stored.get(), value);
    }
}
