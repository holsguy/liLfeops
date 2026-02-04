package com.hustlebook.app.api.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EventDto(
    val id: Int,
    @Json(name = "user_id") val userId: Int,
    val source: String?,
    val title: String,
    val body: String?,
    @Json(name = "occurred_at") val occurredAt: String,
    @Json(name = "triage_status") val triageStatus: String,
    @Json(name = "external_id") val externalId: String?,
    @Json(name = "created_at") val createdAt: String
)

@JsonClass(generateAdapter = true)
data class TaskDto(
    val id: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "goal_id") val goalId: Int?,
    val title: String,
    val notes: String?,
    val status: String,
    @Json(name = "due_date") val dueDate: String?,
    @Json(name = "snoozed_until") val snoozedUntil: String?,
    @Json(name = "completed_at") val completedAt: String?,
    @Json(name = "created_at") val createdAt: String
)

@JsonClass(generateAdapter = true)
data class GoalDto(
    val id: Int,
    @Json(name = "user_id") val userId: Int,
    val title: String,
    @Json(name = "target_date") val targetDate: String?,
    @Json(name = "created_at") val createdAt: String
)

@JsonClass(generateAdapter = true)
data class SubscriptionDto(
    val id: Int,
    @Json(name = "user_id") val userId: Int,
    val merchant: String,
    val amount: Double?,
    val currency: String?,
    @Json(name = "user_intent") val userIntent: String?,
    @Json(name = "cancel_url") val cancelUrl: String?,
    @Json(name = "created_at") val createdAt: String
)
