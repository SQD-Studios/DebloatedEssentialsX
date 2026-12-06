package net.ess3.provider.providers;

import net.ess3.provider.BiomeKeyProvider;
import net.essentialsx.providers.ProviderData;
import net.kyori.adventure.key.Key;
import org.bukkit.block.Block;

@ProviderData(description = "Paper Biome Key Provider")
public class PaperBiomeKeyProvider implements BiomeKeyProvider {
    @Override
    public Key getBiomeKey(final Block block) {
        return block.getBiome().key();
    }
}
