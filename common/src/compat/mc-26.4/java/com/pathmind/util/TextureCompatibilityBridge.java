package com.pathmind.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Registers runtime images through the texture providers that replaced DynamicTexture in 26.4.
 */
public final class TextureCompatibilityBridge {
    private TextureCompatibilityBridge() {
    }

    /** Registers {@code image} under {@code id} and takes ownership of it. */
    public static void registerNativeImage(Minecraft client, Identifier id, String debugName, NativeImage image) {
        String label = debugName == null || debugName.isBlank() ? "pathmind_texture" : debugName;
        try (image) {
            client.getTextureManager().registerProvider(
                id, new PixelProvider(label, image.getWidth(), image.getHeight(), image.getPixels()));
        }
    }

    /**
     * Holds the pixels on the Java heap: the texture manager releases and recreates textures on
     * every resource reload, and gives providers no callback for freeing native memory at the end.
     */
    private record PixelProvider(String label, int width, int height, int[] pixels)
        implements TextureProvider<TextureContents, TextureResources> {

        @Override
        public TextureContents prepareState(ResourceManager resourceManager, Identifier identifier) {
            NativeImage image = new NativeImage(width, height, false);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    image.setPixel(x, y, pixels[y * width + x]);
                }
            }
            return new TextureContents(image, null);
        }

        @Override
        public TextureContents missingState() {
            return TextureContents.createMissing();
        }

        @Override
        public TextureResources createTexture(TextureContents state, Identifier identifier) {
            return TextureResources.from2dImage(() -> label, state.image());
        }

        @Override
        public void dumpContents(Identifier identifier, Path outputDirectory, TextureResources texture) {
            texture.dumpContents(identifier, outputDirectory);
        }

        @Override
        public void releaseTexture(TextureResources texture) {
            texture.close();
        }
    }
}
