package com.weatec.weatecportalv3.features.scoring_dashboard.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ScoringDashboardHorizonStats(
    @SerializedName("stats")
    val stats: HorizonStats? = null,

    @SerializedName("workload")
    val workload: List<Workload>? = null,

    @SerializedName("masters")
    val masters: List<Master>? = null
)

@Serializable
data class HorizonStats(
    @SerializedName("failedJobs")
    val failedJobs: Int? = null,

    @SerializedName("jobsPerMinute")
    val jobsPerMinute: Int? = null,

    @SerializedName("jobsPerHour")
    val jobsPerHour: Int? = null,

    @SerializedName("pausedMasters")
    val pausedMasters: Int? = null,

    @SerializedName("periods")
    val periods: Periods? = null,

    @SerializedName("processes")
    val processes: Int? = null,

    @SerializedName("queueWithMaxRuntime")
    val queueWithMaxRuntime: String? = null,

    @SerializedName("queueWithMaxThroughput")
    val queueWithMaxThroughput: String? = null,

    @SerializedName("recentJobs/perhour")
    val recentJobsPerHour: Int? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("wait")
    val wait: Map<String, Int>? = null,

    @SerializedName("failedJobsPast7Days")
    val failedJobsPast7Days: FailedJobsPast7Days? = null
)

@Serializable
data class Periods(
    @SerializedName("failedJobs")
    val failedJobs: Int? = null,

    @SerializedName("recentJobs")
    val recentJobs: Int? = null
)

@Serializable
data class FailedJobsPast7Days(
    @SerializedName("total")
    val total: Int? = null,

    @SerializedName("perDay")
    val perDay: List<PerDay>? = null
)

@Serializable
data class PerDay(
    @SerializedName("date")
    val date: String? = null,

    @SerializedName("count")
    val count: Int? = null
)

@Serializable
data class Workload(
    @SerializedName("name")
    val name: String? = null,

    @SerializedName("length")
    val length: Int? = null,

    @SerializedName("wait")
    val wait: Int? = null,

    @SerializedName("processes")
    val processes: Int? = null,

    @SerializedName("split_queues")
    val splitQueues: String? = null
)

@Serializable
data class Master(
    @SerializedName("name")
    val name: String? = null,

    @SerializedName("environment")
    val environment: String? = null,

    @SerializedName("pid")
    val pid: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("supervisors")
    val supervisors: List<Supervisor>? = null
)

@Serializable
data class Supervisor(
    @SerializedName("name")
    val name: String? = null,

    @SerializedName("master")
    val master: String? = null,

    @SerializedName("pid")
    val pid: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("processes")
    val processes: Map<String, Int>? = null,

    @SerializedName("options")
    val options: Options? = null
)

@Serializable
data class Options(
    @SerializedName("balance")
    val balance: String? = null,

    @SerializedName("connection")
    val connection: String? = null,

    @SerializedName("queue")
    val queue: String? = null,

    @SerializedName("backoff")
    val backoff: String? = null,

    @SerializedName("force")
    val force: Boolean? = null,

    @SerializedName("maxProcesses")
    val maxProcesses: String? = null,

    @SerializedName("minProcesses")
    val minProcesses: String? = null,

    @SerializedName("maxTries")
    val maxTries: String? = null,

    @SerializedName("maxTime")
    val maxTime: String? = null,

    @SerializedName("maxJobs")
    val maxJobs: String? = null,

    @SerializedName("memory")
    val memory: String? = null,

    @SerializedName("nice")
    val nice: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("workersName")
    val workersName: String? = null,

    @SerializedName("sleep")
    val sleep: String? = null,

    @SerializedName("timeout")
    val timeout: String? = null,

    @SerializedName("balanceCooldown")
    val balanceCooldown: String? = null,

    @SerializedName("balanceMaxShift")
    val balanceMaxShift: String? = null,

    @SerializedName("parentId")
    val parentId: String? = null,

    @SerializedName("rest")
    val rest: String? = null,

    @SerializedName("autoScalingStrategy")
    val autoScalingStrategy: String? = null
)