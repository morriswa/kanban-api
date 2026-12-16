package org.morriswa.kanban.team

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import io.temporal.spring.boot.ActivityImpl
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.TEAM_MEMBER_TASK_QUEUE
import org.morriswa.kanban.model.User
import org.morriswa.kanban.proxy.UserProxy

@ActivityInterface
interface TeamMemberActivities {
    @ActivityMethod
    fun getUserByEmail(email: String): User?
}

@ActivityImpl(taskQueues = [TEAM_MEMBER_TASK_QUEUE])
class TeamMemberActivitiesImpl(
    private val userProxy: UserProxy,
) : TeamMemberActivities {
    override fun getUserByEmail(email: String): User? = userProxy.getUser(email)
}
