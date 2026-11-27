package com.nexuscore;

import com.nexuscore.economy.EconomyService;
import com.nexuscore.economy.MemoryEconomyFallback;
import com.nexuscore.economy.VaultEconomyHook;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class NexusCore extends JavaPlugin {

    private static NexusCore instance;
    private EconomyService economyService;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Initialize Economy
        setupEconomy();

        getLogger().info("NexusCore enabled! Economy provider: " + economyService.getProviderName());

        // TODO: Register Managers, Listeners, Commands
    }

    @Override
    public void onDisable() {
        // TODO: Shutdown routines (save data)
    }

    private void setupEconomy() {
        // Try Vault first
        VaultEconomyHook vaultHook = VaultEconomyHook.tryHook();
        if (vaultHook != null) {
            this.economyService = vaultHook;
        } else {
            // Fallback
            double startBal = getConfig().getDouble("economy.fallback-starting-balance", 1000.0);
            this.economyService = new MemoryEconomyFallback(getDataFolder(), startBal);
            getLogger().warning("Vault not found or not registered! Using internal fallback economy.");
        }
    }

    public static NexusCore getInstance() {
        return instance;
    }

    public EconomyService getEconomy() {
        return economyService;
    }
}
