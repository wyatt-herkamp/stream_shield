package dev.kingtux.streamshield.mixin;

import dev.kingtux.streamshield.ObfuscationState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {

    @Redirect(
        method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/Registry;getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"
        )
    )
    private Object streamShield$filterDebugEntry(Registry<?> registry, ResourceKey<?> key) {
        if (ObfuscationState.INSTANCE.getEnabled() && isHiddenEntry(key)) {
            return null;
        }
        return getValue(registry, key);
    }

    @SuppressWarnings("unchecked")
    private static <T> T getValue(Registry<T> registry, ResourceKey<?> key) {
        return registry.getValue((ResourceKey<T>) key);
    }

    private static boolean isHiddenEntry(ResourceKey<?> key) {
        return key.equals(DebugScreenEntries.PLAYER_POSITION)
            || key.equals(DebugScreenEntries.PLAYER_SECTION_POSITION);
    }
}
