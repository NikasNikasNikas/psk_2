package com.book.book.interceptor;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

@Loggable
@Interceptor
@Priority(100)
public class LogInterceptor {
    @AroundInvoke
    public Object log(InvocationContext ctx) throws Exception {
        System.out.println("[INTERCEPTOR] Entering: " + ctx.getMethod().getName());
        long start = System.currentTimeMillis();
        try {
            return ctx.proceed();
        }
        finally {
            long duration = System.currentTimeMillis() - start;
            System.out.println("[INTERCEPTOR] Exiting: " + ctx.getMethod().getName() +
                    " (took " + duration + "ms)");
        }
    }
}