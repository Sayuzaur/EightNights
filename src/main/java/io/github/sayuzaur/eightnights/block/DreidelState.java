/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.block;
import net.modificationstation.stationapi.api.util.StringIdentifiable;

public enum DreidelState implements StringIdentifiable {
    SPINNING("spinning"),
    NUN("nun"),
    GIML("giml"),
    HEY("hey"),
    SHIN("shin");

    final String dreidelState;

    DreidelState(String dreidelState) {
        this.dreidelState = dreidelState;
    }

    @Override
    public String asString() {
        return this.dreidelState;
    }

    @Override
    public String toString() {
        return asString();
    }
}