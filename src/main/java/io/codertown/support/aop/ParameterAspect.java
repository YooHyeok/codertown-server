package io.codertown.support.aop;

import io.codertown.support.base.CommonLoggerComponent;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Aspect
@Component
public class ParameterAspect extends CommonLoggerComponent {



    @Pointcut("execution(* io.codertown.web.controller..*.*(..))")
    public void ControllerBeforeExecute() {}

    @Before("ControllerBeforeExecute()")
    public void requestLogging(JoinPoint joinPoint) {

        // 실행되는 메서드 이름을 가져오고 출력
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        LOGGER.info(method.getName() + "() 메서드 요청 시작");

        LOGGER.info("요청 시작 시간 = {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        // 메서드에 들어가는 매개변수 배열을 읽어온다.
        Object[] paramArgs = joinPoint.getArgs();
        Map<String, Object> parameter = new HashMap<>();
        for (int i = 0; i < method.getParameters().length; i++) {
            parameter.put(method.getParameters()[i].getName(), paramArgs[i]);
        }
        LOGGER.info("args[] => {}", parameter);
        // 매개변수 배열의 종류와 값을 출력한다.
        for (Object object : paramArgs) {
            if (Objects.nonNull(object)) {
                LOGGER.info("parameter type => {}", object.getClass().getSimpleName());
                LOGGER.info("parameter value => {}", object);
            }
        }

    }

    @AfterReturning("ControllerBeforeExecute()")
    public void afterRequesting(JoinPoint joinPoint) {
        // 실행되는 메서드 이름을 가져온다
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();

        LOGGER.info("요청 종료 시간 = {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        LOGGER.info("요청 종료 , 종료된 메서드 => {}", method.getName());
    }

    @AfterThrowing(pointcut = "ControllerBeforeExecute()", throwing = "exception")
    public void exceptionLogging(JoinPoint joinPoint, Exception exception) {
        // 실행되는 메서드 이름을 가져오고 출력
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        LOGGER.error(method.getName() + "() 메서드 처리 중 예외 발생!!");

        LOGGER.error("예외 발생 시간 = {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }
}
