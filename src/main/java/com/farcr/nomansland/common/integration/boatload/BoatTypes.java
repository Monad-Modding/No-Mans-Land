package com.farcr.nomansland.common.integration.boatload;

import com.farcr.nomansland.NMLEnumParams;
import com.farcr.nomansland.NoMansLand;
import com.farcr.nomansland.common.registry.items.NMLItems;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;

public class BoatTypes {


    public static final BoatloadBoatType MAPLE = BoatloadBoatType.register(BoatloadBoatType.create(NoMansLand.location("maple"),
            NMLEnumParams.MAPLE_BOAT_TYPE.getValue(),
            NMLItems.MAPLE_BOAT::item,
            NMLItems.MAPLE_CHEST_BOAT::item,
            BoatloadIntegration.MAPLE_FURNACE_BOAT::item,
            BoatloadIntegration.LARGE_MAPLE_BOAT::item
    ));

    public static final BoatloadBoatType PINE = BoatloadBoatType.register(BoatloadBoatType.create(NoMansLand.location("pine"),
            NMLEnumParams.PINE_BOAT_TYPE.getValue(),
            NMLItems.PINE_BOAT::item,
            NMLItems.PINE_CHEST_BOAT::item,
            BoatloadIntegration.PINE_FURNACE_BOAT::item,
            BoatloadIntegration.LARGE_PINE_BOAT::item
    ));

    public static final BoatloadBoatType WALNUT = BoatloadBoatType.register(BoatloadBoatType.create(NoMansLand.location("walnut"),
            NMLEnumParams.WALNUT_BOAT_TYPE.getValue(),
            NMLItems.WALNUT_BOAT::item,
            NMLItems.WALNUT_CHEST_BOAT::item,
            BoatloadIntegration.WALNUT_FURNACE_BOAT::item,
            BoatloadIntegration.LARGE_WALNUT_BOAT::item
    ));

    public static final BoatloadBoatType WILLOW = BoatloadBoatType.register(BoatloadBoatType.create(NoMansLand.location("willow"),
            NMLEnumParams.WILLOW_BOAT_TYPE.getValue(),
            NMLItems.WILLOW_BOAT::item,
            NMLItems.WILLOW_CHEST_BOAT::item,
            BoatloadIntegration.WILLOW_FURNACE_BOAT::item,
            BoatloadIntegration.LARGE_WILLOW_BOAT::item
    ));
}
