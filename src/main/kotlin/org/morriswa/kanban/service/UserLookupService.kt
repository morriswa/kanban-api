package org.morriswa.kanban.service

import org.morriswa.core.model.User
import org.morriswa.kanban.proxy.UserProxy
import org.springframework.stereotype.Service

@Service
class UserLookupService(
    private val userProxy: UserProxy,
) {
    fun lookupUsersByEmail(email: String): List<User> = userProxy.searchUserAccountsByEmail(email)
}
