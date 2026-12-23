package doiskin.mixin;

import doiskin.Skins;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class MenuMixin extends Screen {
    protected MenuMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void themNut(CallbackInfo ci) {
        Skins.start();
        addDrawableChild(ButtonWidget.builder(Text.literal("Skin: " + Skins.name), b -> {
            Skins.next();
            b.setMessage(Text.literal("Skin: " + Skins.name));
        }).dimensions(5, 5, 120, 20).build());
    }
} 
