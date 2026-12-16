package com.example.pulselog.core.ai.di

import com.example.pulselog.core.ai.FakeGenAiEngine
import com.example.pulselog.core.ai.MlKitInsightGenerator
import com.example.pulselog.core.ai.habit
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiModuleTest {

    @Test
    fun `provided generator runs on the provided engine`() = runTest {
        val engine = FakeGenAiEngine()

        val generator = AiModule.provideInsightGenerator(engine)
        val insight = generator.generateWeeklyInsight(listOf(habit("Read", streak = 2)), emptyList())

        assertTrue(generator is MlKitInsightGenerator)
        assertEquals(1, engine.generateCalls)
        assertTrue(insight.generatedByAi)
    }
}
