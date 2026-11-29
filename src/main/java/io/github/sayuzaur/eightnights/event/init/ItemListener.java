/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.event.init;

import io.github.sayuzaur.eightnights.item.Gelt;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.minecraft.item.Item;
import net.modificationstation.stationapi.api.event.registry.ItemRegistryEvent;
import net.modificationstation.stationapi.api.mod.entrypoint.EntrypointManager;
import net.modificationstation.stationapi.api.template.item.TemplateFoodItem;
import net.modificationstation.stationapi.api.template.item.TemplateStackableFoodItem;

import java.lang.invoke.MethodHandles;

import static io.github.sayuzaur.eightnights.event.init.InitListener.NAMESPACE;

public class ItemListener {
    static {
        EntrypointManager.registerLookup(MethodHandles.lookup());
    }

    public static Item GELT;
    public static Item LATKES;
    public static Item LATKES_SOURCREAM;
    public static Item LATKES_APPLESAUCE;
    public static Item CHALLAH;
    public static Item PONTSHKE;
    public static Item RUGELACH;

    @EventListener
    public static void registerItems(ItemRegistryEvent event) {
        GELT = new Gelt(NAMESPACE.id("gelt"));
        LATKES = new TemplateStackableFoodItem(NAMESPACE.id("latkes"), 3, false, 4);
        LATKES_SOURCREAM = new TemplateStackableFoodItem(NAMESPACE.id("latkes_sourcream"), 4, false, 4);
        LATKES_APPLESAUCE = new TemplateStackableFoodItem(NAMESPACE.id("latkes_applesauce"), 4, false, 4);
        CHALLAH = new TemplateFoodItem(NAMESPACE.id("challah"), 7, false);
        PONTSHKE = new TemplateFoodItem(NAMESPACE.id("pontshke"), 6, false);
        RUGELACH = new TemplateFoodItem(NAMESPACE.id("rugelach"), 6, false);
    }
}