package com.hustlebook.app.api

import com.hustlebook.app.api.dto.EventDto
import com.hustlebook.app.api.dto.GoalDto
import com.hustlebook.app.api.dto.SubscriptionDto
import com.hustlebook.app.api.dto.TaskDto
import retrofit2.http.GET

interface LifeOpsApi {
    @GET("events")
    suspend fun getEvents(): List<EventDto>

    @GET("tasks")
    suspend fun getTasks(): List<TaskDto>

    @GET("goals")
    suspend fun getGoals(): List<GoalDto>

    @GET("subscriptions")
    suspend fun getSubscriptions(): List<SubscriptionDto>
}
