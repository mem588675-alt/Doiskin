package doiskin.mixin;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class SkinMixin {
    @Unique private static boolean loaded;
    @Unique private static Identifier skin;
    @Unique private static SkinTextures.Model model;

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void doiSkin(CallbackInfoReturnable<SkinTextures> cir) {
        if ((Object) this != MinecraftClient.getInstance().player) return;
        if (!loaded) load();
        if (skin == null) return;
        SkinTextures old = cir.getReturnValue();
        cir.setReturnValue(new SkinTextures(skin, null, old.capeTexture(),
                old.elytraTexture(), model, old.secure()));
    }

    @Unique
    private static void load() {
        loaded = true;
        Path dir = FabricLoader.getInstance().getConfigDir();
        Path file = dir.resolve("skin.png");
        model = SkinTextures.Model.WIDE;
        if (!Files.exists(file)) {
            file = dir.resolve("skin_slim.png");
            model = SkinTextures.Model.SLIM;
        }
        if (!Files.exists(file)) return;
        try (InputStream in = Files.newInputStream(file)) {
            Identifier id = Identifier.of("doiskin", "skin");
            MinecraftClient.getInstance().getTextureManager()
                    .registerTexture(id, new NativeImageBackedTexture(NativeImage.read(in)));
            skin = id;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
} 
