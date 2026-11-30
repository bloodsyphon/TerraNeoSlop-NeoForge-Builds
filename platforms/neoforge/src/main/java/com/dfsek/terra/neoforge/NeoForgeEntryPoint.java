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

import java.util.random.RandomGeneratorFactory;

import com.dfsek.terra.api.command.CommandSender;
import com.dfsek.terra.lifecycle.LifecycleEntryPoint;


@Mod("terra")
public class NeoForgeEntryPoint {
    static {
        // Pre-initialize JDK RandomGeneratorFactory using the system classloader (which owns jdk.random)
        // to avoid FML ModuleClassLoader duplicate ServiceLoader entries.
        ClassLoader previousCl = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(ClassLoader.getSystemClassLoader());
            RandomGeneratorFactory.getDefault();
        } catch(Throwable ignored) {
            // Some minimal/custom JRE runtimes omit jdk.random; fall back safely without failing mod construction.
        } finally {
            Thread.currentThread().setContextClassLoader(previousCl);
        }
    }

    private static final NeoForgePlatform TERRA_PLUGIN = new NeoForgePlatform();

    public NeoForgeEntryPoint() {
        NeoForgeServerCommandManager<CommandSender> manager = new NeoForgeServerCommandManager<>(
            ExecutionCoordinator.asyncCoordinator(),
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
