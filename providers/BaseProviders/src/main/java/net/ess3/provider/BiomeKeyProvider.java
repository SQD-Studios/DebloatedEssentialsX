package net.ess3.provider;

import net.essentialsx.providers.NullableProvider;
import net.kyori.adventure.key.Key;
import org.bukkit.block.Block;

@NullableProvider
public interface BiomeKeyProvider extends Provider {
    Key getBiomeKey(Block block);
}
