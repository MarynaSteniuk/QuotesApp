package ua.steniuk.quotesapp.di

import com.russhwolf.settings.Settings
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ua.steniuk.quotesapp.data.auth.AppAuthRepository
import ua.steniuk.quotesapp.data.onboarding.AppOnboardingRepository
import ua.steniuk.quotesapp.data.quotes.AppQuotesRepository
import ua.steniuk.quotesapp.data.quotes.service.AppQuotesApiService
import ua.steniuk.quotesapp.data.quotes.service.QuotesApiService
import ua.steniuk.quotesapp.data.security.AppSecureStorage
import ua.steniuk.quotesapp.data.security.SecureStorage
import ua.steniuk.quotesapp.domain.auth.AuthRepository
import ua.steniuk.quotesapp.domain.auth.CheckAuthorizedUseCase
import ua.steniuk.quotesapp.domain.auth.LoginUseCase
import ua.steniuk.quotesapp.domain.onboarding.CheckOnboardingCompletedUseCase
import ua.steniuk.quotesapp.domain.onboarding.OnboardingRepository
import ua.steniuk.quotesapp.domain.onboarding.SaveOnboardingCompletedUseCase
import ua.steniuk.quotesapp.domain.quotes.ObtainQuotesPageUseCase
import ua.steniuk.quotesapp.domain.quotes.QuotesRepository
import ua.steniuk.quotesapp.presentation.auth.AuthViewModel
import ua.steniuk.quotesapp.presentation.home.HomeViewModel
import ua.steniuk.quotesapp.presentation.main.MainViewModel
import ua.steniuk.quotesapp.presentation.onboarding.OnboardingViewModel

val appModule = module {
    includes(platformModule, networkModule)

    single<Settings> { Settings() }
    singleOf(::AppSecureStorage) { bind<SecureStorage>() }

    singleOf(::AppQuotesApiService) { bind<QuotesApiService>() }

    singleOf(::AppOnboardingRepository) { bind<OnboardingRepository>() }
    singleOf(::AppAuthRepository) { bind<AuthRepository>() }
    singleOf(::AppQuotesRepository) { bind<QuotesRepository>() }

    factoryOf(::SaveOnboardingCompletedUseCase)
    factoryOf(::CheckOnboardingCompletedUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::CheckAuthorizedUseCase)
    factoryOf(::ObtainQuotesPageUseCase)

    viewModelOf(::MainViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::HomeViewModel)
}

fun initKoin() {
    startKoin {
        modules(appModule)
    }
}