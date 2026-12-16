package ireader.domain.di

import ireader.core.util.DefaultDispatcherProvider
import ireader.core.util.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val localModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider }
    factory<CoroutineScope> { CoroutineScope(Dispatchers.Default + SupervisorJob()) }
}
