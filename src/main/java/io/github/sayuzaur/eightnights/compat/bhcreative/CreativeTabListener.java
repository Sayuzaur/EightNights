/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.compat.bhcreative;

import io.github.sayuzaur.eightnights.event.init.BlockListener;
import io.github.sayuzaur.eightnights.event.init.ItemListener;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.minecraft.item.ItemStack;
import paulevs.bhcreative.api.CreativeTab;
import paulevs.bhcreative.api.SimpleTab;
import paulevs.bhcreative.registry.TabRegistryEvent;

import static io.github.sayuzaur.eightnights.event.init.InitListener.NAMESPACE;

public class CreativeTabListener {
    public static CreativeTab tabEightnights;

    @EventListener
    public void onTabInit(TabRegistryEvent event) {
        tabEightnights = new SimpleTab(NAMESPACE.id("creative_tab"), ItemListener.PONTSHKE);
        event.register(tabEightnights);

        tabEightnights.addItem(new ItemStack(BlockListener.HANUKKIAH));
        tabEightnights.addItem(new ItemStack(BlockListener.DREIDEL));
        //tabEightnights.addItem(new ItemStack(BlockListener.GELT_STACK)); //It's a technical block.
        tabEightnights.addItem(new ItemStack(BlockListener.GARLAND));
        tabEightnights.addItem(new ItemStack(BlockListener.CANDLE));

        tabEightnights.addItem(new ItemStack(ItemListener.GELT));
        tabEightnights.addItem(new ItemStack(ItemListener.LATKES));
        tabEightnights.addItem(new ItemStack(ItemListener.LATKES_SOURCREAM));
        tabEightnights.addItem(new ItemStack(ItemListener.LATKES_APPLESAUCE));
        tabEightnights.addItem(new ItemStack(ItemListener.CHALLAH));
        tabEightnights.addItem(new ItemStack(ItemListener.PONTSHKE));
        tabEightnights.addItem(new ItemStack(ItemListener.RUGELACH));
    }
}