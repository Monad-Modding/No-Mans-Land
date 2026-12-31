package com.farcr.nomansland.common.integration.cavernsandchasms;

import com.farcr.nomansland.common.block.torches.SconceWallTorchBlock;
import com.teamabnormals.caverns_and_chasms.core.registry.CCParticleTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

public class CupricSconceWallTorchBlock extends SconceWallTorchBlock {
    public CupricSconceWallTorchBlock(Properties properties) {
        super(ParticleTypes.FLAME, properties);
    }

    @Override
    protected SimpleParticleType getFlame() {
        return CCParticleTypes.CUPRIC_FIRE_FLAME.get();
    }
}
