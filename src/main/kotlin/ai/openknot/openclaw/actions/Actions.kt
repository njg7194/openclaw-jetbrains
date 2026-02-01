package ai.openknot.openclaw.actions

import ai.openknot.openclaw.OpenClawService
import ai.openknot.openclaw.OpenClawSettings
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.wm.ToolWindowManager
import org.jetbrains.plugins.terminal.ShellTerminalWidget
import org.jetbrains.plugins.terminal.TerminalToolWindowFactory
import org.jetbrains.plugins.terminal.TerminalToolWindowManager

abstract class OpenClawAction : AnAction(), DumbAware {
    
    protected fun getService(e: AnActionEvent): OpenClawService? {
        return e.project?.getService(OpenClawService::class.java)
    }
    
    protected fun notify(e: AnActionEvent, message: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("OpenClaw Notifications")
            .createNotification("🦞 OpenClaw", message, type)
            .notify(e.project)
    }
    
    protected fun runInTerminal(e: AnActionEvent, vararg args: String) {
        val project = e.project ?: return
        val settings = OpenClawSettings.getInstance()
        val command = "${settings.clawdCommand} ${args.joinToString(" ")}"
        
        val terminalManager = TerminalToolWindowManager.getInstance(project)
        val toolWindow = ToolWindowManager.getInstance(project)
            .getToolWindow(TerminalToolWindowFactory.TOOL_WINDOW_ID)
        
        toolWindow?.show {
            terminalManager.createLocalShellWidget(project.basePath, "OpenClaw").also { widget ->
                widget.executeCommand(command)
            }
        }
    }
}

class StatusAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        getService(e)?.checkStatus()?.thenAccept { connected ->
            val status = if (connected) "Connected" else "Disconnected"
            notify(e, "Status: $status", NotificationType.INFORMATION)
        }
    }
}

class ConnectAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        getService(e)?.connect()
    }
    
    override fun update(e: AnActionEvent) {
        e.presentation.isEnabled = getService(e)?.isConnected != true
    }
}

class DisconnectAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        getService(e)?.disconnect()
    }
    
    override fun update(e: AnActionEvent) {
        e.presentation.isEnabled = getService(e)?.isConnected == true
    }
}

class RestartAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        getService(e)?.restart()
    }
}

class SetupAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        runInTerminal(e, "setup")
    }
}

class DoctorAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        runInTerminal(e, "doctor")
    }
}

class DashboardAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        getService(e)?.openDashboard()?.thenAccept { success ->
            if (!success) {
                notify(e, "Failed to open dashboard", NotificationType.ERROR)
            }
        }
    }
}

class TUIAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        runInTerminal(e, "tui")
    }
}

class LogsAction : OpenClawAction() {
    override fun actionPerformed(e: AnActionEvent) {
        runInTerminal(e, "logs", "-f")
    }
}
