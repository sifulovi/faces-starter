package com.sio.starter.security;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

@Interceptor
@RequiresPermission(Permission.EMPLOYEE_VIEW) // the value is ignored when matching
@Priority(Interceptor.Priority.PLATFORM_BEFORE) // before the transaction starts
public class RequiresPermissionInterceptor {

    @Inject
    private CurrentUser user;

    @AroundInvoke
    Object check(InvocationContext context) throws Exception {
        RequiresPermission required = context.getMethod().getAnnotation(RequiresPermission.class);
        if (required == null) {
            required = context.getMethod().getDeclaringClass().getAnnotation(RequiresPermission.class);
        }
        if (!user.can(required.value())) {
            throw new SecurityException("Permission required: " + required.value().getCode());
        }
        return context.proceed();
    }
}
