package com.example.pulselog.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.pulselog.core.model.util.insight.InsightSource

@Entity(tableName = "weekly_insights")
data class WeeklyInsightEntity(
    @PrimaryKey @ColumnInfo(name = "period_end") val periodEnd: Long, // epoch day
    @ColumnInfo(name = "period_start") val periodStart: Long,
    val summary: String,
    @ColumnInfo(name = "trends_json") val trendsJson: String,
    @ColumnInfo(name = "actions_json") val actionsJson: String,
    val source: InsightSource,
    @ColumnInfo(name = "generated_at") val generatedAt: Long,
)
