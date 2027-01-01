package me.vark123.dsrpg.rpgTeleportStone.command;

import lombok.AllArgsConstructor;
import me.vark123.dsrpg.rpgTeleportStone.RpgTeleportStone;
import me.vark123.dsrpg.rpgTeleportStone.model.TeleportPoint;
import me.vark123.dsrpg.rpgTeleportStone.registry.TeleportPointRegistry;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

@AllArgsConstructor
public final class TeleportStoneCommand implements CommandExecutor, TabCompleter {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final String COMMAND_PERMISSION = "rpgteleportstone.admin";

    private final RpgTeleportStone plugin;
    private final TeleportPointRegistry registry;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String @NotNull [] args) {
        if(!sender.hasPermission(COMMAND_PERMISSION)) {
            sender.sendMessage(MM.deserialize("<red>You do not have permission to use this command!</red>"));
            return true;
        }

        if(args.length == 0) {
            sendHelp(sender);
            return true;
        }

        var subCmd = args[0].toLowerCase();
        var newArgs = Arrays.copyOfRange(args, 1, args.length);
        return switch (subCmd) {
            case "point" -> handlePoint(sender, newArgs);
            case "reload" -> handleReload(sender, newArgs);
            default -> {
                sendHelp(sender);
                yield true;
            }
        };
    }

    private boolean handlePoint(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sendPointHelp(sender);
            return true;
        }

        var subCmd = args[0].toLowerCase();
        var newArgs = Arrays.copyOfRange(args, 1, args.length);
        return switch (subCmd) {
            case "create" -> handlePointCreate(sender, newArgs);
            case "set" -> handlePointSet(sender, newArgs);
            case "display" -> handlePointDisplay(sender, newArgs);
            case "delete" -> handlePointDelete(sender, newArgs);
            case "list" -> handlePointList(sender, newArgs);
            default -> {
                sendPointHelp(sender);
                yield true;
            }
        };
    }

    private boolean handlePointCreate(CommandSender sender, String[] args) {
        if(!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize("You must be a player to use this command!"));
            return true;
        }

        if(args.length < 2) {
            sender.sendMessage(MM.deserialize("<red>Correct usage: <i>/teleportstone point create <id> [display]</i></red>"));
            return true;
        }

        var id = args[0].toLowerCase();
        if(!isValidId(id)) {
            sender.sendMessage(MM.deserialize("<red>Id can contain only numbers, letters, _ and -.</red>"));
            return true;
        }

        if(registry.exists(id)) {
            sender.sendMessage(MM.deserialize("<red>Point with id <white>"+id+"</white> alread exists</red>"));
            return true;
        }

        var displayName = args.length >= 2 ?
                String.join(" ", Arrays.copyOfRange(args, 1, args.length)) :
                "<green>"+id+"</green>";

        var created = registry.create(id, displayName, player.getLocation());
        if(created) {
            sender.sendMessage(MM.deserialize("<green>Create point <white>"+id+" [</white>"+displayName+"<white>]</white>"));
        }
        else {
            sender.sendMessage(MM.deserialize("<red>Creating point has finished with failure!</red>"));
        }
        return true;
    }

    private boolean handlePointSet(CommandSender sender, String[] args) {
        if(!(sender instanceof Player player)) {
            sender.sendMessage(MM.deserialize("You must be a player to use this command!"));
            return true;
        }

        if(args.length == 0) {
            sender.sendMessage(MM.deserialize("<red>Correct usage: <i>/teleportstone point set <id></i></red>"));
            return true;
        }

        var id = args[0].toLowerCase();
        if(!registry.exists(id)) {
            sender.sendMessage(MM.deserialize("<red>Point with id <white>"+id+"</white> doesn't exists</red>"));
            return true;
        }

        var updated = registry.setLocation(id, player.getLocation());
        if(updated) {
            sender.sendMessage(MM.deserialize("<green>Updated localization of point <white>"+id+"</white>"));
        }
        else {
            sender.sendMessage(MM.deserialize("<red>Updating point localization has finished with failure!</red>"));
        }
        return true;
    }

    private boolean handlePointDisplay(CommandSender sender, String[] args) {

        if(args.length < 2) {
            sender.sendMessage(MM.deserialize("<red>Correct usage: <i>/teleportstone point display <id> [display]</i></red>"));
            return true;
        }

        var id = args[0].toLowerCase();
        if(!registry.exists(id)) {
            sender.sendMessage(MM.deserialize("<red>Point with id <white>"+id+"</white> doesn't exists</red>"));
            return true;
        }

        var displayName = args.length >= 2 ?
                String.join(" ", Arrays.copyOfRange(args, 1, args.length)) :
                "<green>"+id+"</green>";

        var updated = registry.setDisplayName(id, displayName);
        if(updated) {
            sender.sendMessage(MM.deserialize("<green>Updated display name of point <white>"+id+" [</white>"+displayName+"<white>]</white>"));
        }
        else {
            sender.sendMessage(MM.deserialize("<red>Updating point display name has finished with failure!</red>"));
        }
        return true;
    }

    private boolean handlePointDelete(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(MM.deserialize("<red>Correct usage: <i>/teleportstone point delete <id></i></red>"));
            return true;
        }

        var id = args[0].toLowerCase();
        if(!registry.exists(id)) {
            sender.sendMessage(MM.deserialize("<red>Point with id <white>"+id+"</white> doesn't exists</red>"));
            return true;
        }

        var deleted = registry.delete(id);
        if(deleted) {
            sender.sendMessage(MM.deserialize("<green>Deleted point <white>"+id+"</white>"));
        } else {
            sender.sendMessage(MM.deserialize("<red>Deleting point has finished with failure!</red>"));
        }
        return true;
    }

    private boolean handlePointList(CommandSender sender, String[] args) {
        var points = registry.getAll();
        if(points.isEmpty()) {
            sender.sendMessage(MM.deserialize("<red>No points found!</red>"));
            return true;
        }

        sender.sendMessage(MM.deserialize("<gold><b>Defined points:</b></gold>"));
        for(var point : points) {
            sender.sendMessage(MM.deserialize(
                    "<gray>- <white>"+point.getId()+"</white> → " + point.getDisplayName() +
                          " <dark_gray>(" + point.getWorldName() + " " +
                          String.format("%.1f %.1f %.1f", point.getX(), point.getY(), point.getZ()) + ")</dark_gray>"
            ));
        }
        return true;
    }

    private boolean handleReload(CommandSender sender, String[] args) {
        try {
            registry.load();
            //TODO - inne rejestry do przeładowania

            sender.sendMessage(MM.deserialize("<green>Reloaded RpgTeleportStone plugin."));
            sender.sendMessage(MM.deserialize("<green>Loaded "+registry.size()+" teleport points"));
        } catch (Exception ex) {
            sender.sendMessage(MM.deserialize("<red>Failed to reload RpgTeleportStone plugin. Check console!"));
            plugin.getLogger().severe("Failed to reload RpgTeleportStone plugin: "+ex.getMessage());
            ex.printStackTrace();
        }
        return true;
    }

    private boolean isValidId(String id) {
        return id.matches("^[a-zA-Z0-9_-]+$");
    }

    private void sendHelp(@NotNull CommandSender sender) {
        sender.sendMessage(MM.deserialize("<green>Teleport Stone Command Help:</green>"));
        sender.sendMessage(MM.deserialize("<yellow>/teleportstone point ...</yellow> <gray>- zarzadzanie punktami</gray>"));
        sender.sendMessage(MM.deserialize("<yellow>/teleportstone reload</yellow> <gray>- przeladowanie configow</gray>"));
    }

    private void sendPointHelp(CommandSender sender) {
        sender.sendMessage(MM.deserialize("<green>TeleportStone Point Command Help:</green>"));
        sender.sendMessage(MM.deserialize("<yellow>/teleportstone point create <id> [display]</yellow>"));
        sender.sendMessage(MM.deserialize("<yellow>/teleportstone point set <id></yellow>"));
        sender.sendMessage(MM.deserialize("<yellow>/teleportstone point display <id> [display]</yellow>"));
        sender.sendMessage(MM.deserialize("<yellow>/teleportstone point delete <id></yellow>"));
        sender.sendMessage(MM.deserialize("<yellow>/teleportstone point list</yellow>"));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String @NotNull [] args) {
        if(!sender.hasPermission(COMMAND_PERMISSION))
            return Collections.emptyList();

        if(args.length == 1)
            return filter(List.of("point", "reload"), args[0]);


        if (args.length == 2 && args[0].equalsIgnoreCase("point")) {
            return filter(List.of("create", "set", "display", "delete", "list"), args[1]);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("point")) {
            String action = args[1].toLowerCase();
            if (action.equals("set") || action.equals("display") || action.equals("delete")) {
                return filter(
                        registry.getAll().stream().map(TeleportPoint::getId).collect(Collectors.toList()),
                        args[2]
                );
            }
        }

        return Collections.emptyList();
    }

    private @Nullable List<String> filter(List<String> options, @NotNull String input) {
        var lower = input.toLowerCase();
        List<String> result = new ArrayList<>();
        for(var option : options) {
            if(option.toLowerCase().startsWith(input)) {
                result.add(option);
            }
        }
        return result;
    }
}
