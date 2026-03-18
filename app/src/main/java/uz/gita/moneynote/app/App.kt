package uz.gita.moneynote.app

import android.app.Application
import uz.gita.moneynote.data.local.LocalStroge

class App: Application() {

    override fun onCreate() {
        super.onCreate()
        LocalStroge.init(this)
    }
}