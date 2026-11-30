package com.dfsek.terra.lifecycle;

import net.minecraft.server.command.ServerCommandSource;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.brigadier.BrigadierManagerHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dfsek.terra.api.command.CommandSender;
import com.dfsek.terra.api.event.events.platform.CommandRegistrationEvent;


public final class LifecycleEntryPoint {
    private static final Logger logger = LoggerFactory.getLogger(LifecycleEntryPoint.class);

    public static <M extends CommandManager<CommandSender> & BrigadierManagerHolder<CommandSender, ServerCommandSource>> void initialize(
        String modName,
        LifecyclePlatform platform,
        M commandManager
    ) {
        logger.info("Initializing Terra {} mod...", modName);

        commandManager.brigadierManager().setNativeNumberSuggestions(false);

        platform.getEventManager().callEvent(new CommandRegistrationEvent(commandManager));
    }
}
