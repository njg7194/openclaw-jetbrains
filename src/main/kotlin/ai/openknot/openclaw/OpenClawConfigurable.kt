package ai.openknot.openclaw

import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JSpinner
import javax.swing.SpinnerNumberModel

class OpenClawConfigurable : Configurable {
    
    private var mainPanel: JPanel? = null
    private var commandField: JBTextField? = null
    private var autoConnectCheckbox: JBCheckBox? = null
    private var refreshSpinner: JSpinner? = null
    private var notifyCheckbox: JBCheckBox? = null
    
    override fun getDisplayName(): String = "OpenClaw"
    
    override fun createComponent(): JComponent? {
        commandField = JBTextField()
        autoConnectCheckbox = JBCheckBox("Automatically connect on project open")
        refreshSpinner = JSpinner(SpinnerNumberModel(5, 1, 60, 1))
        notifyCheckbox = JBCheckBox("Show notifications on status change")
        
        mainPanel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel("OpenClaw command:"), commandField!!, 1, false)
            .addComponent(autoConnectCheckbox!!, 1)
            .addLabeledComponent(JBLabel("Status refresh interval (seconds):"), refreshSpinner!!, 1, false)
            .addComponent(notifyCheckbox!!, 1)
            .addComponentFillVertically(JPanel(), 0)
            .panel
        
        return mainPanel
    }
    
    override fun isModified(): Boolean {
        val settings = OpenClawSettings.getInstance()
        return commandField?.text != settings.clawdCommand ||
               autoConnectCheckbox?.isSelected != settings.autoConnect ||
               (refreshSpinner?.value as? Int) != settings.statusRefreshSeconds ||
               notifyCheckbox?.isSelected != settings.notifyOnStatusChange
    }
    
    override fun apply() {
        val settings = OpenClawSettings.getInstance()
        settings.clawdCommand = commandField?.text ?: "openclaw"
        settings.autoConnect = autoConnectCheckbox?.isSelected ?: false
        settings.statusRefreshSeconds = (refreshSpinner?.value as? Int) ?: 5
        settings.notifyOnStatusChange = notifyCheckbox?.isSelected ?: true
    }
    
    override fun reset() {
        val settings = OpenClawSettings.getInstance()
        commandField?.text = settings.clawdCommand
        autoConnectCheckbox?.isSelected = settings.autoConnect
        refreshSpinner?.value = settings.statusRefreshSeconds
        notifyCheckbox?.isSelected = settings.notifyOnStatusChange
    }
}
