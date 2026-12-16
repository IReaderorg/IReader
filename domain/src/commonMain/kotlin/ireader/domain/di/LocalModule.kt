package ireader.domain.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val localModule = module {

    factory<CoroutineScope> { CoroutineScope(Dispatchers.Default + SupervisorJob()) }
}
