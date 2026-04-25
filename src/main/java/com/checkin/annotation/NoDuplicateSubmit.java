package com.checkin.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoDuplicateSubmit {

    int expireTime() default 3;
}
