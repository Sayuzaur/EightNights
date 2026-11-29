/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.compat.whatsthis;

import io.github.sayuzaur.eightnights.block.Dreidel;
import io.github.sayuzaur.eightnights.block.Hanukkiah;
import io.github.sayuzaur.eightnights.block.GeltStack;
import io.github.sayuzaur.eightnights.block.DreidelState;
import io.github.sayuzaur.eightnights.event.init.BlockListener;
import net.danygames2014.whatsthis.api.IProbeHitData;
import net.danygames2014.whatsthis.api.IProbeInfo;
import net.danygames2014.whatsthis.api.IProbeInfoProvider;
import net.danygames2014.whatsthis.api.ProbeMode;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.block.BlockState;

import static io.github.sayuzaur.eightnights.event.init.InitListener.NAMESPACE;

public class ProbeInfoProvider implements IProbeInfoProvider {
    private static final String DREIDEL_TEXTURE = "/assets/eightnights/stationapi/textures/gui/dreidel.png";
    private static final String CANDLE_TEXTURE = "/assets/eightnights/stationapi/textures/item/candle.png";
    private static final String GELT_TEXTURE = "/assets/eightnights/stationapi/textures/item/gelt.png";
    private static final int ICON_SIZE = 8;

    @Override
    public String getID() {
        return NAMESPACE.id("info_provider").toString();
    }

    @Override
    public void addProbeInfo(ProbeMode mode, IProbeInfo probeInfo, PlayerEntity player, World world, BlockState state, IProbeHitData data) {
        String nameSuffix = "";
        if (state.getBlock() == BlockListener.DREIDEL) {
            DreidelState dreidelResult = state.get(Dreidel.DREIDEL_STATE);
            String dreidelProbeText;
            int u = 0;
            int v = 0;
            int w = 8;
            int h = 8;
            switch (dreidelResult) {
                case SPINNING -> {
                    w = 0;
                    h = 0;
                }
                //case NUN -> u = 0;
                case GIML -> u = 8;
                case HEY -> v = 8;
                case SHIN -> {
                    u = 8;
                    v = 8;
                }
            }
            if (dreidelResult == DreidelState.SPINNING) {
                dreidelProbeText = probeKey("spinning");
            } else {
                String resultPrefix = probeKey("result");
                dreidelProbeText = resultPrefix + " " + probeKey("dreidel." + dreidelResult.asString());
            }
            probeInfo.horizontal()
                    .text(dreidelProbeText)
                    .icon(DREIDEL_TEXTURE, u, v, w, h, probeInfo.defaultIconStyle()
                            .width(16).height(16)
                            .textureWidth(16).textureHeight(16));

        } else if (state.getBlock() == BlockListener.HANUKKIAH) {
            int candleCount = state.get(Hanukkiah.NUM_CANDLES);
            if (candleCount != 1) nameSuffix = "s";
            probeInfo.horizontal()
                    //.item(new ItemStack(BlockListener.CANDLE.asItem(), candleCount), new ItemStyle().width(8).height(8))
                    .text(candleCount + " " + blockKey("candle") + nameSuffix)
                    .icon(CANDLE_TEXTURE, 0, 0, ICON_SIZE, ICON_SIZE, probeInfo.defaultIconStyle()
                            .width(ICON_SIZE).height(ICON_SIZE)
                            .textureWidth(ICON_SIZE).textureHeight(ICON_SIZE));

        } else if (state.getBlock() == BlockListener.GELT_STACK) {
            int geltCount = state.get(GeltStack.NUM_GELT);
            probeInfo.horizontal()
                    .text(geltCount + " " + itemKey("gelt"))
                    .icon(GELT_TEXTURE, 0, 0, ICON_SIZE, ICON_SIZE, probeInfo.defaultIconStyle()
                            .width(ICON_SIZE).height(ICON_SIZE)
                            .textureWidth(ICON_SIZE).textureHeight(ICON_SIZE));
        }
    }

    private String probeKey(String textKey) {
        return "{*probe." + NAMESPACE + "." + textKey + "*}";
    }

    private String itemKey(String textKey) {
        return "{*item." + NAMESPACE + "." + textKey + ".name*}";
    }

    private String blockKey(String textKey) {
        return "{*tile." + NAMESPACE + "." + textKey + ".name*}";
    }
}
