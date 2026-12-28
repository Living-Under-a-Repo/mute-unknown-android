package com.dynamicdevapps.muteunknown.core

import android.app.role.RoleManager
import android.content.Context

object SetupStatusHelper {

    fun hasContactsPermission(context: Context): Boolean {
        return ContactLookupHelper.hasContactsPermission(context)
    }

    fun hasCallScreeningRole(context: Context): Boolean {
        val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            ?: return false
        return roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }

    fun isSetupComplete(context: Context): Boolean {
        return hasContactsPermission(context) && hasCallScreeningRole(context)
    }
}
