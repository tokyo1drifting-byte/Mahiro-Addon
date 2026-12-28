package com.mahiro.addon.commands;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.command.CommandSource;

public class MahiroCommand extends Command {

    public MahiroCommand() {
        super("mahiro", "Mahiro addon commands.");
    }

    @EventHandler
    private void onExecute(CommandSource source, String[] args) {
        if (args.length == 0) {
            sendHelp(source);
            return;
        }

        switch (args[0].toLowerCase()) {
            case "help":
                sendHelp(source);
                break;
            case "toggle":
                if (args.length < 2) {
                    source.sendError(Component.literal("Usage: /mahiro toggle <module>"));
                    return;
                }
                toggleModule(source, args[1]);
                break;
            default:
                source.sendError(Component.literal("Unknown subcommand. Use /mahiro help"));
                break;
        }
    }

    private void sendHelp(CommandSource source) {
        source.sendSuccess(Component.literal("§5--- Mahiro Addon Commands ---"));
        source.sendSuccess(Component.literal("/mahiro help - Show this help"));
        source.sendSuccess(Component.literal("/mahiro toggle <module> - Toggle a module"));
        source.sendSuccess(Component.literal("Available modules: aim, attack, backtrack, sprint, safewalk, step"));
    }

    private void toggleModule(CommandSource source, String moduleName) {
        var module = Modules.get().getActiveByName(moduleName);
        if (module == null) {
            module = Modules.get().getByAlias(moduleName);
        }
        
        if (module == null) {
            source.sendError(Component.literal("Module not found: " + moduleName));
            return;
        }

        module.toggle();
        source.sendSuccess(Component.literal("Toggled " + module.title + " §" + (module.isActive() ? "a" : "o")));
    }
}