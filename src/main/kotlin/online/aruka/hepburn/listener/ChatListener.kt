package online.aruka.hepburn.listener

import io.papermc.paper.event.player.AsyncChatEvent
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.minimessage.MiniMessage
import online.aruka.hepburn.Hepburn
import online.aruka.hepburn.HepburnAPI
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

object ChatListener: Listener {
    @EventHandler
    fun AsyncChatEvent.onChat() {
        /*
         * canceled: pass
         * NOT async: this event fired by plugins
         * NOT contained the allow list: pass
         */
        if (this.isCancelled || !this.isAsynchronous || !Hepburn.cfg.contained(this.player.uniqueId)) {
            return
        }

        val input: String = (this.originalMessage() as TextComponent).content()
        val translated: String = HepburnAPI.fromLatin(input).getOrNull() ?: return
        this.message(this.originalMessage().append(MiniMessage.miniMessage().deserialize("<gold>($translated)")))
    }
}