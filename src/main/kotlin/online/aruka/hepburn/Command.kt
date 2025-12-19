package online.aruka.hepburn

import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.entity.Player

object Command {
    // /hepburn [true|false]
    val hepburn: LiteralArgumentBuilder<CommandSourceStack> = Commands.literal("hepburn")
        .then(Commands.argument("status", BoolArgumentType.bool())
            .executes { ctx ->
                val v: Boolean = ctx.getArgument("status", Boolean::class.java)
                val player: Player = ctx.source.sender as? Player ?: return@executes 1
                if (Hepburn.cfg.contained(player.uniqueId)) {
                    // Enabled
                    if (!v) {
                        // turn off
                        Hepburn.cfg.remove(player.uniqueId)
                        player.sendMessage(MiniMessage.miniMessage().deserialize("Latin convert: <red>Disabled"))
                    }
                } else {
                    // Disabled
                    if (v) {
                        // turn on
                        Hepburn.cfg.add(player.uniqueId)
                        player.sendMessage(MiniMessage.miniMessage().deserialize("Latin convert: <green>Enabled"))
                    }
                }

                return@executes 1
            }
        )
}