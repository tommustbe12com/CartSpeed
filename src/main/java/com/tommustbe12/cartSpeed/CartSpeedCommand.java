package com.tommustbe12.cartSpeed;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CartSpeedCommand implements CommandExecutor, TabCompleter {

    private static final double DEFAULT_NEAREST_RADIUS = 12.0D;

    private final CartSpeed plugin;
    private final MinecartSpeedManager minecartSpeedManager;

    public CartSpeedCommand(CartSpeed plugin, MinecartSpeedManager minecartSpeedManager) {
        this.plugin = plugin;
        this.minecartSpeedManager = minecartSpeedManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "This command is OP-only.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "Usage:");
            sender.sendMessage(ChatColor.GRAY + "/" + label + " global <multiplier>");
            sender.sendMessage(ChatColor.GRAY + "/" + label + " nearest <multiplier> [radius]");
            sender.sendMessage(ChatColor.GRAY + "/" + label + " reload");
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "global" -> {
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /" + label + " global <multiplier>");
                    return true;
                }

                Double mult = parseMultiplier(args[1]);
                if (mult == null) {
                    sender.sendMessage(ChatColor.RED + "Invalid multiplier. Use a number > 0 (e.g. 0.1, 1, 2.5).");
                    return true;
                }

                minecartSpeedManager.setGlobalMultiplier(mult);
                minecartSpeedManager.applyToLoadedMinecarts();
                minecartSpeedManager.saveToConfig();

                sender.sendMessage(ChatColor.GREEN + "Global minecart speed multiplier set to " + ChatColor.WHITE + mult);
                return true;
            }
            case "nearest" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can use /" + label + " nearest.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /" + label + " nearest <multiplier> [radius]");
                    return true;
                }

                Double mult = parseMultiplier(args[1]);
                if (mult == null) {
                    sender.sendMessage(ChatColor.RED + "Invalid multiplier. Use a number > 0 (e.g. 0.1, 1, 2.5).");
                    return true;
                }

                double radius = DEFAULT_NEAREST_RADIUS;
                if (args.length >= 3) {
                    try {
                        radius = Double.parseDouble(args[2]);
                    } catch (NumberFormatException ignored) {
                        sender.sendMessage(ChatColor.RED + "Invalid radius. Use a number (e.g. 12).");
                        return true;
                    }
                    if (radius <= 0) {
                        sender.sendMessage(ChatColor.RED + "Radius must be > 0.");
                        return true;
                    }
                }

                Minecart nearest = findNearestMinecart(player.getLocation(), radius);
                if (nearest == null) {
                    sender.sendMessage(ChatColor.RED + "No minecart found within " + radius + " blocks.");
                    return true;
                }

                minecartSpeedManager.setMinecartMultiplier(nearest.getUniqueId(), mult);
                minecartSpeedManager.applyToMinecart(nearest);
                minecartSpeedManager.saveToConfig();

                sender.sendMessage(ChatColor.GREEN + "Minecart speed multiplier set to " + ChatColor.WHITE + mult
                        + ChatColor.GREEN + " for nearest minecart (" + ChatColor.WHITE + nearest.getUniqueId() + ChatColor.GREEN + ").");
                return true;
            }
            case "reload" -> {
                minecartSpeedManager.loadFromConfig();
                minecartSpeedManager.applyToLoadedMinecarts();
                sender.sendMessage(ChatColor.GREEN + "CartSpeed config reloaded.");
                return true;
            }
            default -> {
                sender.sendMessage(ChatColor.RED + "Unknown subcommand. Use /" + label + " for help.");
                return true;
            }
        }
    }

    private static Double parseMultiplier(String raw) {
        try {
            double value = Double.parseDouble(raw);
            if (value <= 0) {
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Minecart findNearestMinecart(Location origin, double radius) {
        double bestDistSq = Double.MAX_VALUE;
        Minecart best = null;
        for (Minecart minecart : origin.getWorld().getNearbyEntitiesByType(Minecart.class, origin, radius)) {
            double distSq = minecart.getLocation().distanceSquared(origin);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = minecart;
            }
        }
        return best;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length == 1) {
            String start = args[0].toLowerCase(Locale.ROOT);
            for (String option : List.of("global", "nearest", "reload")) {
                if (option.startsWith(start)) {
                    out.add(option);
                }
            }
            return out;
        }

        if (args.length == 2 && (args[0].equalsIgnoreCase("global") || args[0].equalsIgnoreCase("nearest"))) {
            return List.of("1", "0.1", "2");
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("nearest")) {
            return List.of("12", "24", "48");
        }

        return out;
    }
}

