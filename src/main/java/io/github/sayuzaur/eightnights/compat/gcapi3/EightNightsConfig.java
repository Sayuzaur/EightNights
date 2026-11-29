/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.compat.gcapi3;

import net.glasslauncher.mods.gcapi3.api.ConfigEntry;
import net.glasslauncher.mods.gcapi3.api.ConfigRoot;

public class EightNightsConfig {
    /*
    GCAPI translation straight up doesn't work for me. Might be because, according to console log,
    GCAPI reads translations way before STAPI finishes resource reload with LanguageManager.
    I'm leaving translation keys here anyway, maybe one day I'll get it to work.
    */
    @ConfigRoot(value = "interactions_config", visibleName = "EightNights Interactions", index = 0, nameKey = "gcapi3.eightnights.root.interactions.name")
    public static final EightNightsConfig.InteractionsConfig ENIGHTS_INTERACTIONS = new EightNightsConfig.InteractionsConfig();

    public static class InteractionsConfig {
        @ConfigEntry(name = "Show Dreidel Result Particle", nameKey = "gcapi3.eightnights.dreidel.result_particle.name",
                description = "Dreidel after spinning emits particle showing the result.", descriptionKey = "gcapi3.eightnights.dreidel.result_particle.desc")
        public Boolean dreidelResultParticle = true;

        @ConfigEntry(name = "Show Dreidel Spin Particles", nameKey = "gcapi3.eightnights.dreidel.spin_particle.name",
                description = "Dreidel when spinning emits dust-like particles.", descriptionKey = "gcapi3.eightnights.dreidel.spin_particle.desc")
        public Boolean dreidelSpinParticle = true;

        @ConfigEntry(name = "Classic Random NumberGen for Dreidel", nameKey = "gcapi3.eightnights.dreidel.simple_rand.name",
                description = "Use simple random number generation for Dreidel spin results.", descriptionKey = "gcapi3.eightnights.dreidel.simple_rand.desc",
                hidden = true)
        public Boolean simpleRandDreidel = false;

        @ConfigEntry(name = "Round Up Gelt Count", nameKey = "gcapi3.eightnights.gelt.round_up.name",
                description = "When right-clicking on Gelt Stack, it takes half of Gelt from it. For odd numbers, set true to round up, false to round down.", descriptionKey = "gcapi3.eightnights.gelt.round_up.desc")
        public Boolean roundUpGelt = true;
    }
}
