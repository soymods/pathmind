package com.pathmind.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.lang.reflect.Constructor;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Bridges NativeImageBackedTexture constructor differences across 1.21.x targets.
 */
public final class TextureCompatibilityBridge {
    private TextureCompatibilityBridge() {
    }

    /** Registers {@code image} under {@code id} and takes ownership of it. */
    public static void registerNativeImage(Minecraft client, Identifier id, String debugName, NativeImage image) {
        client.getTextureManager().register(id, createNativeImageBackedTexture(debugName, image));
    }

    private static DynamicTexture createNativeImageBackedTexture(String debugName, NativeImage image) {
        if (image == null) {
            return null;
        }

        try {
            Constructor<DynamicTexture> supplierCtor = DynamicTexture.class
                .getConstructor(Supplier.class, NativeImage.class);
            Supplier<String> supplier = () -> debugName == null || debugName.isBlank() ? "pathmind_texture" : debugName;
            return supplierCtor.newInstance(supplier, image);
        } catch (ReflectiveOperationException ignored) {
        }

        try {
            Constructor<DynamicTexture> imageCtor = DynamicTexture.class
                .getConstructor(NativeImage.class);
            return imageCtor.newInstance(image);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unsupported NativeImageBackedTexture constructor set.", e);
        }
    }
}
