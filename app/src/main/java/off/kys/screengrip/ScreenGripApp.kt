package off.kys.screengrip

import android.app.Application
import off.kys.screengrip.di.appModule
import off.kys.screengrip.di.dataModule
import off.kys.screengrip.di.domainModule
import off.kys.screengrip.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class ScreenGripApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@ScreenGripApp)
            modules(appModule, dataModule, domainModule, viewModelModule)
        }
    }
}
