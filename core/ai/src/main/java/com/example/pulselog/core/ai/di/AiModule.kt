package com.example.pulselog.core.ai.di

import com.example.pulselog.core.ai.insight.AdaptiveInsightGenerator
import com.example.pulselog.core.ai.insight.FallbackInsightGenerator
import com.example.pulselog.core.ai.insight.MlKitInsightGenerator
import com.example.pulselog.core.ai.engine.GenAiEngine
import com.example.pulselog.core.ai.engine.MlKitGenAiEngine
import com.example.pulselog.core.domain.repository.InsightGenerator
import com.example.pulselog.core.domain.repository.PreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

/**
 * Hilt bindings for on-device AI.
 *
 * - [InsightGenerator] (domain): [AdaptiveInsightGenerator], so `GenerateWeeklyInsight` gets
 *   Gemini Nano when allowed and available, and the rule-based fallback otherwise.
 * - [GenAiEngine]: model status and download, e.g. for a "Download AI model" prompt in Insights.
 *
 * App-wide singletons so every screen shares one ML Kit client. The classes themselves carry no
 * DI annotations, so tests construct them directly with fakes.
 */
@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideGenAiEngine(): GenAiEngine = MlKitGenAiEngine()

    @Provides
    @Singleton
    fun provideInsightGenerator(
        preferences: PreferencesRepository,
        engine: GenAiEngine,
        clock: Clock
    ): InsightGenerator = AdaptiveInsightGenerator(
        preferences = preferences,
        engine = engine,
        aiGenerator = MlKitInsightGenerator(engine, clock),
        fallbackGenerator = FallbackInsightGenerator(clock)
    )
}
