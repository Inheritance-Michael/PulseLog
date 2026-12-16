package com.example.pulselog.core.ai.di

import com.example.pulselog.core.ai.functions.AppFunctionDataSource
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.Optional

/**
 * Declares [AppFunctionDataSource] as optional, so the app compiles before anything implements it.
 * While unbound, the AppFunctions answer "not available yet" instead of failing.
 *
 * To enable them, bind an implementation backed by the repositories, e.g. in `:core:database`:
 * ```
 * @Binds abstract fun bindAppFunctionDataSource(impl: RepositoryAppFunctionDataSource): AppFunctionDataSource
 * ```
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppFunctionsModule {

    @BindsOptionalOf
    abstract fun optionalAppFunctionDataSource(): AppFunctionDataSource
}

/** Gives the system-created AppFunction service access to the Hilt graph. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppFunctionsEntryPoint {
    fun dataSource(): Optional<AppFunctionDataSource>
}
