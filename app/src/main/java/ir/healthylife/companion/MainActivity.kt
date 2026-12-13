package ir.healthylife.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels

class MainActivity : ComponentActivity() {
    private val vm: MainVM by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.createChannel(this)
        Reminders.schedule(this)
        setContent { AppRoot(vm) }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshDay()
    }
}
