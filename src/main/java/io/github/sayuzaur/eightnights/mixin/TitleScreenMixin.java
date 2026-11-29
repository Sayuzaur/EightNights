/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Calendar;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Shadow
    private String splashText;

    @Inject(method = "init()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resource/language/TranslationStorage;"
                            + "getInstance()Lnet/minecraft/client/resource/language/TranslationStorage;", ordinal = 0))
    private void eightnights$setDateSplash(CallbackInfo ci, @Local Calendar calendar) {
        //Hardcoded dates, it will work only for 2026. I have whole next year to get it done properly.
        if (calendar.get(Calendar.YEAR) == 2026 && calendar.get(Calendar.MONTH) == Calendar.DECEMBER && calendar.get(Calendar.HOUR_OF_DAY) > 14) {
            switch (calendar.get(Calendar.DAY_OF_MONTH)){
                case 4 -> this.splashText = "First Night!";
                case 5 -> this.splashText = "Second Night!";
                case 6 -> this.splashText = "Third Night!";
                case 7 -> this.splashText = "Fourth Night!";
                case 8 -> this.splashText = "Fifth Night!";
                case 9 -> this.splashText = "Sixth Night!";
                case 10 -> this.splashText = "Seventh Night!";
                case 11 -> this.splashText = "Eighth Night!";
            }
        }
    }
}