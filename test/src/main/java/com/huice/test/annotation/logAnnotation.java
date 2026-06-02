package com.huice.test.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)//作用在方法上
@Retention(RetentionPolicy.RUNTIME)//运行时有效
@Documented
public @interface logAnnotation {
    String value() default "";
}
