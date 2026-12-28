package com.mahin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
public class Plugin extends JavaPlugin implements Listener {
    private String UpdateStatus = "Unable to check for updates";
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        String VersionString = "";
        int VersionInteger = 0;
        HttpURLConnection GithubRequest = null;
        Scanner scanner = null;
        try {
            GithubRequest = (HttpURLConnection) new URI("https://api.github.com/repos/MahinBro001238/TopCommand/releases/latest").toURL().openConnection();
            GithubRequest.setConnectTimeout(5000);
            GithubRequest.setReadTimeout(5000);
            scanner = new Scanner(GithubRequest.getInputStream());
            VersionString = scanner.useDelimiter("\\A").next().split("\"tag_name\"\\s*:\\s*\"v")[1].split("\"")[0];
            scanner.close();
            GithubRequest.disconnect();
            VersionInteger = Integer.parseInt(VersionString.replace(".", ""));
        }
        catch (Exception e) {
            if (GithubRequest != null) {
                GithubRequest.disconnect();
            }
            if (scanner != null) {
                scanner.close();
            }
        }
        if (VersionInteger > 100) {
            UpdateStatus = "There is a new version available: v" + VersionString;
        }
        else if (VersionInteger == 100) {
            UpdateStatus = "You are using the latest version";
        }
        else {
            UpdateStatus = "Unable to check for updates";
        }
        new Metrics(this, 36343);
        getLogger().info("=============================================");
        getLogger().info("Top Command v1.0.0");
        getLogger().info("Made by MahinBro001238");
        getLogger().info("Licensed under the Apache License 2.0");
        getLogger().info("For support: https://discord.gg/8yrbGUCFFD");
        getLogger().info(UpdateStatus);
        getLogger().info("Top Command has been enabled");
        getLogger().info("=============================================");
    }
    @EventHandler
    public void OnPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (UpdateStatus.startsWith("There is a new version available: v") && player.hasPermission("topcommand.top")) {
            player.sendMessage(ChatColor.YELLOW + "[Top Command] " + UpdateStatus);
        }
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender.hasPermission("topcommand.top")) {
            if (args.length == 0) {
                if (sender instanceof Player) {
                    Player CommandExecutor = (Player) sender;
                    Location TopLocation = CommandExecutor.getLocation();
                    TopLocation.setY(CommandExecutor.getWorld().getHighestBlockYAt(TopLocation.getBlockX(), TopLocation.getBlockZ()) + 1);
                    CommandExecutor.teleport(TopLocation);
                    CommandExecutor.sendMessage(ChatColor.GREEN + "Teleported to the top.");
                }
                else {
                    sender.sendMessage("You can only teleport other players to the top.");
                }
            }
            else if (args.length == 1) {
                if (sender.hasPermission("topcommand.other")) {
                    Player TargetPlayer = Bukkit.getPlayerExact(args[0]);
                    if (TargetPlayer != null) {
                        Location TopLocation = TargetPlayer.getLocation();
                        TopLocation.setY(TargetPlayer.getWorld().getHighestBlockYAt(TopLocation.getBlockX(), TopLocation.getBlockZ()) + 1);
                        TargetPlayer.teleport(TopLocation);
                        TargetPlayer.sendMessage(ChatColor.YELLOW + "You have been teleported to the top by " + sender.getName() + ".");
                        sender.sendMessage(ChatColor.GREEN + "Teleported " + TargetPlayer.getName() + " to the top.");
                    }
                    else {
                        sender.sendMessage(ChatColor.RED + "Player " + args[0] + " not found.");
                    }
                }
                else {
                    sender.sendMessage(ChatColor.RED + "You don't have permission to teleport other players.");
                }
            }
            else {
                sender.sendMessage(ChatColor.RED + "Usage: /top [player]");
            }
        }
        else {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
        }
        return true;
    }
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return null;
        }
        return new ArrayList<>();
    }
    @Override
    public void onDisable() {
        getLogger().info("Top Command v1.0.0 has been disabled");
    }
}