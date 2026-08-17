package off.kys.screengrip.di

import off.kys.screengrip.data.repository.ScreenConfigRepository
import off.kys.screengrip.domain.usecase.*
import off.kys.screengrip.presentation.home.HomeViewModel
import off.kys.screengrip.presentation.permissions.PermissionsViewModel
import off.kys.screengrip.service.OverlayManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { OverlayManager(androidContext()) }
}

val dataModule = module {
    single { ScreenConfigRepository(androidContext()) }
}

val domainModule = module {
    single { CheckPermissionsUseCase(androidContext()) }
    single { SaveConfigUseCase(get()) }
    single { GetConfigUseCase(get()) }
    single { ApplyScreenConfigUseCase(androidContext()) }
}

val viewModelModule = module {
    viewModel { PermissionsViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get()) }
}
