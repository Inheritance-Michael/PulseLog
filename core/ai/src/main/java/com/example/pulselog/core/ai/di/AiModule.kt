package com.example.pulselog.core.ai.di

import com.example.pulselog.core.ai.InsightGenerator
import com.example.pulselog.core.ai.MlKitInsightGenerator
import com.example.pulselog.core.ai.engine.GenAiEngine
import com.example.pulselog.core.ai.engine.MlKitGenAiEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt bindings for on-device AI.
 *
 * Consumers inject the interfaces only:
 * - [InsightGenerator]: weekly reflections, Gemini Nano with automatic rule-based fallback.
 * - [GenAiEngine]: model status and download, e.g. for a "Download AI model" prompt in Insights.
 *
 * Both are app-wide singletons so every screen shares one ML Kit client. The implementations stay
 * free of DI annotations, so unit tests can construct them directly with fakes.
 */
@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideGenAiEngine(): GenAiEngine = MlKitGenAiEngine()

    @Provides
    @Singleton
    fun provideInsightGenerator(engine: GenAiEngine): InsightGenerator =
        MlKitInsightGenerator(engine = engine)
}
