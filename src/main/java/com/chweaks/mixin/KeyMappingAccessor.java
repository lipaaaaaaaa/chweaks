package com.chweaks.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
	@Accessor("key")
	InputConstants.Key chweaks$getKey();

	@Accessor("clickCount")
	int chweaks$getClickCount();

	@Accessor("clickCount")
	void chweaks$setClickCount(int count);
}
