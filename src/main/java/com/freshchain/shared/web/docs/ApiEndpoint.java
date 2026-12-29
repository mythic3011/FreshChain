package com.freshchain.shared.web.docs;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Repeatable(ApiEndpoints.class)
public @interface ApiEndpoint {
    String method();
    String subPath() default "";
    String summary();
    Class<?> requestType() default Void.class;
    Class<?> responseType() default Void.class;
    String requestExample() default "";
    String responseExample() default "";
    String[] tags() default {};
    boolean requiresCsrf() default false;
}
