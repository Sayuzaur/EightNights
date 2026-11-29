/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.compat.whatsthis;

import net.danygames2014.whatsthis.event.BlockProbeInfoProviderRegistryEvent;
import net.mine_diver.unsafeevents.listener.EventListener;

public class ProbeInfoListener {
    @EventListener
    public void probeInfoRegistry(BlockProbeInfoProviderRegistryEvent event) {
        event.registerProvider(new ProbeInfoProvider());
    }
}