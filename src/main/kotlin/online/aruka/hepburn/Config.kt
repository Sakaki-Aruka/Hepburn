package online.aruka.hepburn

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.FileNotFoundException
import java.nio.file.Path
import java.util.UUID
import kotlin.io.path.createDirectory
import kotlin.io.path.createFile
import kotlin.io.path.notExists

internal class Config(private val enabled: MutableList<UUID>) {

    fun contained(id: UUID): Boolean {
        return synchronized(this.enabled) {
            id in enabled
        }
    }

    fun add(id: UUID) {
        synchronized(this.enabled) {
            this.enabled.add(id)
        }
    }

    fun remove(id: UUID) {
        synchronized(this.enabled) {
            this.enabled.remove(id)
        }
    }

    companion object {
        private fun configPath(): Path {
            return Hepburn.pl.dataPath.resolve("config.json")
        }

        val EMPTY_CONFIG = Config(mutableListOf())

        fun load(): Result<Config> {
            if (configPath().notExists()) {
                return Result.failure(FileNotFoundException("config.json not found."))
            }

            val lines: List<String> = configPath().toFile()
                .takeIf { it.canRead() }
                ?.readLines()
                ?: return Result.failure(IllegalStateException("config.json could not read."))

            return try {
                Result.success(Gson().fromJson(lines.joinToString(""), Config::class.java))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        fun save() {
            val prettyPrint = GsonBuilder().setPrettyPrinting().create()
            if (configPath().notExists()) {
                Hepburn.pl.dataPath.createDirectory()
                configPath().createFile()
            }

            if (!configPath().toFile().canWrite()) {
                Hepburn.pl.logger.warning("failed to save to config.json")
                return
            }

            configPath().toFile().writeText(prettyPrint.toJson(Hepburn.cfg))
        }
    }
}