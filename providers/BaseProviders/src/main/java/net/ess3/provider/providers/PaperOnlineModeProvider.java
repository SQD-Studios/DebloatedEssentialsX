package net.ess3.provider.providers;

import net.ess3.provider.OnlineModeProvider;
import net.essentialsx.providers.ProviderData;
import org.bukkit.Bukkit;

@ProviderData(description = "Paper Online Mode Provider", weight = 1)
public class PaperOnlineModeProvider implements OnlineModeProvider {
    @Override
    public String getOnlineModeString() {
        return Bukkit.getServerConfig().isProxyOnlineMode() ? "Online Mode" : "Offline Mode";
    }
}
