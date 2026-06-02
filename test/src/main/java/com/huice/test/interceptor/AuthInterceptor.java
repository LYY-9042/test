package com.huice.test.interceptor;

import com.huice.test.annotation.LoginRequired;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.Interceptor;
import org.hibernate.query.sqm.mutation.internal.Handler;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

//认证拦截器，通过注解注明是否进行拦截，验证是否携带有效token
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {
    public boolean preHandler(HttpServletRequest request, HttpServletResponse response,Object handler) throws Exception {
        //排除静态资源
        if(handler instanceof HandlerMethod) {
            //强转
            HandlerMethod handlerMethod = (HandlerMethod)handler;
            //获取注解
            LoginRequired loginRequired = handlerMethod.getMethodAnnotation(LoginRequired.class);
            //标记了注解则验证
            if(loginRequired != null) {
                String token = request.getHeader("token");
                if(token != null) {
                    //可重定向或给前端返回数据
                    return false;
                }
                //TODO对token进行校验

            }


        }
        //其他情况放行
        return true;
    }
}
