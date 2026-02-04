package com.hustlebook.app.api

import com.hustlebook.app.api.dto.EventDto
import com.hustlebook.app.api.dto.GoalDto
import com.hustlebook.app.api.dto.SubscriptionDto
import com.hustlebook.app.api.dto.TaskDto

/**
 * Fetches events, tasks, goals, and subscriptions from the LifeOps backend.
 * Requires the user to be logged in (Bearer token).
 */
class SyncRepository {

    private val api get() = ApiModule.lifeOpsApi

    suspend fun fetchEvents(): Result<List<EventDto>> =
        runCatching { api.getEvents() }

    suspend fun fetchTasks(): Result<List<TaskDto>> =
        runCatching { api.getTasks() }

    suspend fun fetchGoals(): Result<List<GoalDto>> =
        runCatching { api.getGoals() }

    suspend fun fetchSubscriptions(): Result<List<SubscriptionDto>> =
        runCatching { api.getSubscriptions() }
}
