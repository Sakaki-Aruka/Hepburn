package online.aruka.hepburn

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import online.aruka.hepburn.listener.ChatListener
import org.bukkit.plugin.java.JavaPlugin

class Hepburn : JavaPlugin() {

    companion object {
        internal lateinit var cfg: Config
        internal lateinit var pl: Hepburn
    }

    override fun onEnable() {
        // Plugin startup logic
        pl = this
        cfg = Config.load().let { config ->
            config.getOrNull() ?: run {
                pl.logger.warning("failed to load config. It will use an EmptyConfig.")
                Config.EMPTY_CONFIG
            }
        }
        server.pluginManager.registerEvents(ChatListener, this)

        this.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { commands ->
            commands.registrar().register(Command.hepburn.build())
        }
    }

    override fun onDisable() {
        // Plugin shutdown logic
        Config.save()
    }
}
