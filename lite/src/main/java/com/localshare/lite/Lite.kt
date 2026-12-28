package com.localshare.lite

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.DocumentsContract
import com.localshare.app.SafFileSource
import com.localshare.app.server.AssetProvider
import com.localshare.app.server.CompositeFileSource
import com.localshare.app.server.FileSource
import com.localshare.app.server.MiniServer
import com.localshare.app.server.ServerConfig
import java.io.File
import java.io.IOException
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

/** The whole state of the app in one place: the server, the shared folders and a few settings. */
object Lite {
    private lateinit var app: Context
    private lateinit var sp: SharedPreferences
    private val cfg = ServerConfig()
    @Volatile private var server: MiniServer? = null
    private val srcCache = HashMap<String, SafFileSource>() // one source per folder, so the server and the Files screen share caches
    private val names = HashMap<String, String>()
    @Volatile private var comp: FileSource? = null
    private var ready = false

    /** The last reason sharing could not start (shown on Home). */
    @Volatile var error: String? = null

    fun init(c: Context) {
        if (ready) return
        ready = true
        app = c.applicationContext
        sp = app.getSharedPreferences("lite", Context.MODE_PRIVATE)
        sp.getString("folder", null)?.let { old -> // 0.1.0 kept a single folder
            if (!sp.contains("folders")) sp.edit().putString("folders", old).apply()
            sp.edit().remove("folder").apply()
        }
        cfg.password = password
        cfg.lowRam = lowRam
        cfg.reduceLoad = lowRam
        cfg.maxClients = if (lowRam) 3 else 5
        cfg.allowUploads = guestUploads
        cfg.askToJoin = askToJoin
        cfg.gameEnabled = false // games are heavy and are not part of Lite
    }

    // ---- folders ----

    var folders: List<String>
        get() = (sp.getString("folders", "") ?: "").split('\n').filter { it.isNotEmpty() }
        private set(v) { sp.edit().putString("folders", v.joinToString("\n")).apply() }

    fun addFolder(uri: String) { if (uri !in folders) { folders = folders + uri; changed() } }
    fun removeFolder(uri: String) { folders = folders - uri; srcCache.remove(uri); changed() }

    private fun changed() { comp = null; files()?.let { server?.setFileSource(it) } }

    fun folderName(uri: String): String = names.getOrPut(uri) {
        try {
            val t = Uri.parse(uri)
            val doc = DocumentsContract.buildDocumentUriUsingTree(t, DocumentsContract.getTreeDocumentId(t))
            app.contentResolver.query(doc, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "Folder"
        } catch (e: Exception) { "Folder" }
    }

    /** What guests see and what the Files screen browses: one top-level entry per shared folder. Null when nothing is shared yet. */
    @Synchronized
    fun files(): FileSource? {
        if (folders.isEmpty()) return null
        comp?.let { return it }
        val used = HashSet<String>()
        val m = LinkedHashMap<String, FileSource>()
        for (f in folders) m[CompositeFileSource.mountName(folderName(f), used)] = srcCache.getOrPut(f) { SafFileSource(app, Uri.parse(f)) }
        return CompositeFileSource(m).also { comp = it }
    }

    // ---- settings ----

    var password: String
        get() = sp.getString("pw", "") ?: ""
        set(v) { sp.edit().putString("pw", v).apply(); cfg.password = v }
    var lowRam: Boolean
        get() = sp.getBoolean("low", true)
        set(v) { sp.edit().putBoolean("low", v).apply(); cfg.lowRam = v; cfg.reduceLoad = v; cfg.maxClients = if (v) 3 else 5 }
    var guestUploads: Boolean
        get() = sp.getBoolean("up", false)
        set(v) { sp.edit().putBoolean("up", v).apply(); cfg.allowUploads = v }
    var askToJoin: Boolean
        get() = sp.getBoolean("ask", false)
        set(v) { sp.edit().putBoolean("ask", v).apply(); cfg.askToJoin = v }
    var port: Int
        get() = sp.getInt("port", 8080)
        set(v) { sp.edit().putInt("port", v).apply() } // used the next time sharing starts

    // ---- running ----

    val running get() = server != null

    /** @return an error message, or null when sharing is on. */
    @Synchronized
    fun start(): String? {
        if (server != null) return null
        val src = files() ?: return "Add a folder first".also { error = it }
        return try {
            val s = MiniServer(cfg, src, AssetProvider { name ->
                try { app.assets.open("web/$name").use { it.readBytes() } } catch (e: IOException) { null }
            })
            s.setInbox(File(app.filesDir, "Received").also { it.mkdirs() })
            s.start(port)
            server = s
            error = null
            null
        } catch (e: Exception) { ("Could not start on port $port: ${e.message}").also { error = it } }
    }

    @Synchronized
    fun stop() { server?.stop(); server = null }

    fun trim() { server?.trimMemory() }

    /** People connected now (and those waiting to be let in). */
    fun people(): List<MiniServer.SessionInfo> = server?.sessions() ?: emptyList()
    fun kick(id: String) { server?.kick(id) }
    fun answer(id: String, allow: Boolean) { server?.approve(id, allow) }

    fun urls(): List<String> {
        val p = server?.port() ?: return emptyList()
        return ips().map { "http://$it:$p" }
    }

    private fun ips(): List<String> = try {
        Collections.list(NetworkInterface.getNetworkInterfaces())
            .filter { n -> n.isUp && !n.isLoopback && listOf("rmnet", "ccmni", "pdp").none { n.name.startsWith(it) } }
            .sortedBy { n -> if (listOf("wlan", "swlan", "ap", "eth").any { n.name.startsWith(it) }) 0 else 1 }
            .flatMap { Collections.list(it.inetAddresses) }
            .filter { it is Inet4Address && it.isSiteLocalAddress }
            .mapNotNull { it.hostAddress }
    } catch (e: Exception) { emptyList() }
}
