package ai.openknot.openclaw

import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.util.Consumer
import java.awt.Component
import java.awt.event.MouseEvent
import javax.swing.Icon

class OpenClawStatusWidgetFactory : StatusBarWidgetFactory {
    
    override fun getId(): String = "OpenClawStatusWidget"
    
    override fun getDisplayName(): String = "OpenClaw Status"
    
    override fun isAvailable(project: Project): Boolean = true
    
    override fun createWidget(project: Project): StatusBarWidget =
        OpenClawStatusWidget(project)
    
    override fun disposeWidget(widget: StatusBarWidget) {
        Disposer.dispose(widget)
    }
    
    override fun canBeEnabledOn(statusBar: StatusBar): Boolean = true
}

class OpenClawStatusWidget(private val project: Project) : StatusBarWidget, StatusBarWidget.TextPresentation {
    
    private var statusBar: StatusBar? = null
    private val service = project.getService(OpenClawService::class.java)
    
    private val statusListener: (Boolean, String) -> Unit = { _, _ ->
        statusBar?.updateWidget(ID())
    }
    
    init {
        service.addStatusListener(statusListener)
    }
    
    override fun ID(): String = "OpenClawStatusWidget"
    
    override fun getPresentation(): StatusBarWidget.WidgetPresentation = this
    
    override fun install(statusBar: StatusBar) {
        this.statusBar = statusBar
    }
    
    override fun dispose() {
        service.removeStatusListener(statusListener)
        statusBar = null
    }
    
    override fun getText(): String {
        return if (service.isConnected) "🦞 OpenClaw" else "🦞 ⏸"
    }
    
    override fun getAlignment(): Float = Component.CENTER_ALIGNMENT
    
    override fun getTooltipText(): String {
        return if (service.isConnected) {
            "OpenClaw: Connected"
        } else {
            "OpenClaw: Disconnected (click to connect)"
        }
    }
    
    override fun getClickConsumer(): Consumer<MouseEvent>? = Consumer {
        if (service.isConnected) {
            service.disconnect()
        } else {
            service.connect()
        }
    }
}
