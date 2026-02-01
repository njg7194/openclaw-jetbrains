package ai.openknot.openclaw

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

@Service(Service.Level.PROJECT)
class OpenClawService(private val project: Project) {
    
    private val logger = Logger.getInstance(OpenClawService::class.java)
    private val executor: ScheduledExecutorService = Executors.newScheduledThreadPool(1)
    
    var isConnected: Boolean = false
        private set
    
    var status: String = "unknown"
        private set
    
    private val statusListeners = mutableListOf<(Boolean, String) -> Unit>()
    
    init {
        // Start periodic status check
        executor.scheduleAtFixedRate({
            checkStatus()
        }, 0, 5, TimeUnit.SECONDS)
    }
    
    fun addStatusListener(listener: (Boolean, String) -> Unit) {
        statusListeners.add(listener)
    }
    
    fun removeStatusListener(listener: (Boolean, String) -> Unit) {
        statusListeners.remove(listener)
    }
    
    private fun notifyListeners() {
        statusListeners.forEach { it(isConnected, status) }
    }
    
    fun checkStatus(): CompletableFuture<Boolean> {
        return CompletableFuture.supplyAsync {
            val result = executeCommand("gateway", "status")
            val wasConnected = isConnected
            
            isConnected = result.success && result.output.contains("running")
            status = if (isConnected) "running" else "stopped"
            
            if (wasConnected != isConnected) {
                notifyListeners()
            }
            
            isConnected
        }
    }
    
    fun connect(): CompletableFuture<Boolean> {
        return CompletableFuture.supplyAsync {
            notify("Starting OpenClaw gateway...", NotificationType.INFORMATION)
            val result = executeCommand("gateway", "start")
            if (result.success) {
                notify("OpenClaw gateway started", NotificationType.INFORMATION)
                checkStatus().get()
            } else {
                notify("Failed to start OpenClaw: ${result.error}", NotificationType.ERROR)
                false
            }
        }
    }
    
    fun disconnect(): CompletableFuture<Boolean> {
        return CompletableFuture.supplyAsync {
            notify("Stopping OpenClaw gateway...", NotificationType.INFORMATION)
            val result = executeCommand("gateway", "stop")
            if (result.success) {
                isConnected = false
                status = "stopped"
                notifyListeners()
                notify("OpenClaw gateway stopped", NotificationType.INFORMATION)
                true
            } else {
                notify("Failed to stop OpenClaw: ${result.error}", NotificationType.ERROR)
                false
            }
        }
    }
    
    fun restart(): CompletableFuture<Boolean> {
        return CompletableFuture.supplyAsync {
            notify("Restarting OpenClaw gateway...", NotificationType.INFORMATION)
            val result = executeCommand("gateway", "restart")
            if (result.success) {
                notify("OpenClaw gateway restarted", NotificationType.INFORMATION)
                checkStatus().get()
            } else {
                notify("Failed to restart OpenClaw: ${result.error}", NotificationType.ERROR)
                false
            }
        }
    }
    
    fun openDashboard(): CompletableFuture<Boolean> {
        return CompletableFuture.supplyAsync {
            val result = executeCommand("dashboard")
            result.success
        }
    }
    
    private fun executeCommand(vararg args: String): CommandResult {
        val settings = OpenClawSettings.getInstance()
        val command = mutableListOf(settings.clawdCommand)
        command.addAll(args)
        
        return try {
            val processBuilder = ProcessBuilder(command)
            processBuilder.redirectErrorStream(false)
            
            val process = processBuilder.start()
            
            val output = BufferedReader(InputStreamReader(process.inputStream))
                .readText()
            val error = BufferedReader(InputStreamReader(process.errorStream))
                .readText()
            
            val exitCode = process.waitFor()
            
            CommandResult(
                success = exitCode == 0,
                output = output,
                error = error,
                exitCode = exitCode
            )
        } catch (e: Exception) {
            logger.warn("Failed to execute OpenClaw command: ${command.joinToString(" ")}", e)
            CommandResult(
                success = false,
                output = "",
                error = e.message ?: "Unknown error",
                exitCode = -1
            )
        }
    }
    
    private fun notify(message: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("OpenClaw Notifications")
            .createNotification("🦞 OpenClaw", message, type)
            .notify(project)
    }
    
    data class CommandResult(
        val success: Boolean,
        val output: String,
        val error: String,
        val exitCode: Int
    )
    
    fun dispose() {
        executor.shutdown()
    }
}
