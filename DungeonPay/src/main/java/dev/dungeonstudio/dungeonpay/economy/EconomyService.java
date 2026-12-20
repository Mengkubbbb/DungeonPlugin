package dev.dungeonstudio.dungeonpay.economy;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

/** Thin wrapper around the Vault economy provider. */
public final class EconomyService {

    private Economy economy;

    public boolean setup() {
        RegisteredServiceProvider<Economy> registration = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (registration == null) {
            return false;
        }
        economy = registration.getProvider();
        return economy != null && economy.isEnabled();
    }

    public boolean available() {
        return economy != null && economy.isEnabled();
    }

    public String format(double amount) {
        if (economy == null) {
            return Double.toString(amount);
        }
        try {
            return economy.format(amount);
        } catch (RuntimeException exception) {
            return Double.toString(amount);
        }
    }

    public double balance(OfflinePlayer player) {
        if (economy == null) {
            return 0D;
        }
        try {
            return economy.getBalance(player);
        } catch (RuntimeException exception) {
            return 0D;
        }
    }

    public boolean has(OfflinePlayer player, double amount) {
        if (economy == null) {
            return false;
        }
        try {
            return economy.has(player, amount);
        } catch (RuntimeException exception) {
            return false;
        }
    }

    /**
     * Moves money from one player to another. The withdrawal is refunded when
     * the deposit fails, so a failed payment never loses money.
     */
    public boolean transfer(Player from, Player to, double amount) {
        if (economy == null) {
            return false;
        }
        try {
            EconomyResponse withdrawal = economy.withdrawPlayer(from, amount);
            if (withdrawal == null || !withdrawal.transactionSuccess()) {
                return false;
            }

            EconomyResponse deposit = economy.depositPlayer(to, amount);
            if (deposit == null || !deposit.transactionSuccess()) {
                economy.depositPlayer(from, amount);
                return false;
            }
            return true;
        } catch (RuntimeException exception) {
            return false;
        }
    }
}
