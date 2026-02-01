package ai.openknot.openclaw

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "OpenClawSettings",
    storages = [Storage("openclaw.xml")]
)
class OpenClawSettings : PersistentStateComponent<OpenClawSettings.State> {
    
    data class State(
        var clawdCommand: String = "openclaw",
        var autoConnect: Boolean = false,
        var statusRefreshSeconds: Int = 5,
        var notifyOnStatusChange: Boolean = true
    )
    
    private var myState = State()
    
    override fun getState(): State = myState
    
    override fun loadState(state: State) {
        myState = state
    }
    
    var clawdCommand: String
        get() = myState.clawdCommand
        set(value) { myState.clawdCommand = value }
    
    var autoConnect: Boolean
        get() = myState.autoConnect
        set(value) { myState.autoConnect = value }
    
    var statusRefreshSeconds: Int
        get() = myState.statusRefreshSeconds
        set(value) { myState.statusRefreshSeconds = value }
    
    var notifyOnStatusChange: Boolean
        get() = myState.notifyOnStatusChange
        set(value) { myState.notifyOnStatusChange = value }
    
    companion object {
        fun getInstance(): OpenClawSettings =
            ApplicationManager.getApplication().getService(OpenClawSettings::class.java)
    }
}
