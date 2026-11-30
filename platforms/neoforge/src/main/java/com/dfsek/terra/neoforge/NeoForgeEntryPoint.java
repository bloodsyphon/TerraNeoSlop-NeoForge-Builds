/*
 * This file is part of Terra.
 *
 * Terra is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Terra is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Terra.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.dfsek.terra.neoforge;

import net.minecraft.server.command.ServerCommandSource;
import net.neoforged.fml.common.Mod;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.neoforge.NeoForgeServerCommandManager;

import com.dfsek.terra.api.command.CommandSender;
import com.dfsek.terra.lifecycle.LifecycleEntryPoint;


@Mod("terra")
public class NeoForgeEntryPoint {
    private static final NeoForgePlatform TERRA_PLUGIN = new NeoForgePlatform();

    public NeoForgeEntryPoint() {
        NeoForgeServerCommandManager<CommandSender> manager = new NeoForgeServerCommandManager<>(
            ExecutionCoordinator.simpleCoordinator(),
            SenderMapper.create(
                serverCommandSource -> (CommandSender) serverCommandSource,
                commandSender -> (ServerCommandSource) commandSender
            )
        );
        LifecycleEntryPoint.initialize("NeoForge", TERRA_PLUGIN, manager);
    }

    public static NeoForgePlatform getPlatform() {
        return TERRA_PLUGIN;
    }
}
