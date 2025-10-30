package com.fushenglu.game.common.web.log.aop;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.fushenglu.game.common.core.base.Constants;
import com.fushenglu.game.common.core.dto.OperationLogDTO;
import com.fushenglu.game.common.core.event.OperationLogEvent;
import com.fushenglu.game.common.core.resolver.Ip2RegionResolver;
import com.fushenglu.game.common.core.resolver.UserIdResolver;
import com.fushenglu.game.common.web.log.annotation.Loggable;
import com.fushenglu.game.common.web.util.RequestUtils;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 操作日志切面 (事件生产者)
 * <p>融合了精细的参数处理逻辑，包括：
 *  <li>1. 智能区分Query/Form参数和Request Body参数。</li>
 *  <li>2. 过滤文件上传、HTTP原生对象等非业务参数。</li>
 *  <li>3. 实现固定和动态的参数脱敏。</li>
 *  <li>4. 截断过长的参数和返回值，防止日志膨胀。</li>
 *  <li>5. 优先将参数转换为Map进行精确、安全的脱敏。</li>
 *  <li>6. 提供了备用的字符串替换脱敏方案，增强健壮性。</li>
 * </p>
 *
 *
 * <p>职责:
 * 1. 拦截所有被 {@link Loggable} 注解的方法。
 * 2. 在方法执行前后收集请求信息、用户信息、操作结果等。
 * 3. 将收集到的信息封装成 {@link com.fushenglu.game.common.core.dto.OperationLogDTO}。
 * 4. 发布一个 {@link com.fushenglu.game.common.core.event.OperationLogEvent} 事件。
 * </p>
 *
 * <p>
 * 该切面完全解耦，不依赖任何具体的业务实现，只依赖于 common-core 中定义的抽象接口和事件。
 * </p>
 *
 * @author YourName
 */
@Component
@Aspect
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
@Slf4j
public class ControllerLogAop {

    /**
     * Spring的事件发布器，用于发布日志事件。
     */
    private final ApplicationEventPublisher eventPublisher;

    /**
     * IP地区解析器。
     * 使用 @Autowired(required = false) 实现可插拔功能。
     * 如果Spring容器中没有找到IpRegionResolver的实现Bean，此字段将为null，程序不会报错。
     */
    @Autowired(required = false)
    private Ip2RegionResolver ip2RegionResolver;

    /**
     * 用户ID解析器。
     * 同样实现为可插拔，允许在没有用户登录的场景下（例如公开接口）正常工作。
     * @deprecated 建议使用 Sa-Token 提供的 StpUtil.getLoginId() 方法获取用户ID
     */
    @Autowired(required = false)
    @Deprecated
    private UserIdResolver userIdResolver;

    /**
     * 系统默认需要脱敏的请求/响应字段
     * User：password、checkPassword、oldPassword、newPassword、checkNewPassword
     */
    private static final String[] MASK_PARAMS = {"password", "checkPassword", "oldPassword", "newPassword", "newPassword", "checkNewPassword", "captcha", "token", "email", "passwordCode"};

    public ControllerLogAop(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * 定义切点，匹配所有被 {@link Loggable} 注解标记的方法。
     * 'controllerLog' 参数使得我们可以在通知方法中直接获取到注解实例。
     *
     * @param loggable {@link Loggable} 注解实例
     */
    @Pointcut("@annotation(loggable)")
    private void logPointcut(Loggable loggable) {

    }

    /**
     * 环绕通知，这是日志切面的核心。
     * 它能在目标方法执行前后都进行操作，并能捕获异常。
     *
     * @param joinPoint  ProceedingJoinPoint 实例，可以控制目标方法的执行。
     * @param loggable  从切点传递过来的注解实例。
     * @return 目标方法的返回值。
     * @throws Throwable 抛出目标方法可能发生的任何异常。
     */
    @Around("logPointcut(loggable)")
    public Object doAround(ProceedingJoinPoint joinPoint, Loggable loggable) throws Throwable {
        // 记录方法开始执行的时间点 (使用纳秒更精确)
        long startTime = System.nanoTime();

        // 用于存储目标方法的返回值
        Object result = null;
        // 用于存储目标方法抛出的异常
        Throwable throwable = null;

        try {
            // 关键：执行目标方法
            result = joinPoint.proceed();
            // 如果方法正常执行完毕，将结果返回
            return result;
        } catch (Throwable e) {
            // 关键：如果目标方法抛出异常，捕获它
            throwable = e;
            // 关键：必须将异常继续向上抛出，否则全局异常处理器将无法捕获，事务也不会回滚
            throw e;
        } finally {
            // 关键：无论方法是正常返回还是抛出异常，finally块中的代码都将被执行
            // 计算方法执行耗时（毫秒）
            long executionTime = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);

            // 调用私有方法来处理日志事件的发布
            publishLogEvent(joinPoint, loggable, result, throwable, executionTime);
        }
    }

    /**
     * 封装并发布日志事件的私有方法。
     * 将所有复杂的逻辑收敛于此，保持环绕通知的整洁。
     *
     * @param joinPoint     切点信息，用于获取方法签名等
     * @param loggable      注解实例，用于获取日志描述和类型
     * @param result        目标方法的返回值 (如果正常执行)
     * @param throwable     目标方法抛出的异常 (如果发生异常)
     * @param executionTime 方法执行耗时 (毫秒)
     */
    private void publishLogEvent(ProceedingJoinPoint joinPoint, Loggable loggable, Object result, Throwable throwable, long executionTime) {
        try {
            // 从Spring的请求上下文中获取HttpServletRequest对象
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            // 使用我们封装的工具类获取客户端真实IP
            String clientIp = RequestUtils.getClientIp(request);

            // 使用建造者模式构建日志DTO，代码更清晰
            OperationLogDTO.OperationLogDTOBuilder logBuilder = OperationLogDTO.builder()
                    // 从注解中获取业务描述和操作类型
                    .description(loggable.description())
                    .operatorType(loggable.operatorType().getOperatorValue())
                    // 设置耗时
                    .executionTime(executionTime)
                    // 从request中获取请求信息
                    .uri(request.getRequestURI())
                    .requestMethod(request.getMethod())
                    // 从切点中获取完整的类名和方法名
                    .classMethod(joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName())
                    // 设置IP
                    .ip(clientIp)
                    // 关键：调用IP解析器接口，如果注入成功则解析，否则为"未知"
                    .location(ip2RegionResolver != null ? ip2RegionResolver.resolve(clientIp) : "未知")
                    .userId(StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : Constants.NULL_ID);

            // 关键：调用生产级的参数序列化方法
            String params = serializeAndDesensitizeParams(joinPoint, request);
            logBuilder.params(truncate(params, 2000)); // 截断过长的参数

            // 根据方法是否抛出异常来设置结果
            if (throwable != null) {
                logBuilder.result(1); // 1 代表异常
                // 记录异常的简短信息
                logBuilder.exceptionInfo(truncate(throwable.getMessage(), 2000));
            } else {
                logBuilder.result(0); // 0 代表正常
                // 序列化返回值
                String jsonResult = JSON.toJSONString(result);
                logBuilder.jsonResult(truncate(jsonResult, 2000)); // 截断过长的返回值
            }

            // 关键：构建DTO并发布事件。整个切面的工作到此结束。
            eventPublisher.publishEvent(new OperationLogEvent(logBuilder.build()));

        } catch (Exception e) {
            // 异常捕获：确保日志切面自身的任何错误都不会影响到主业务流程的执行。
            log.error("日志切面发布事件时发生内部错误", e);
        }
    }

    /**
     * 序列化并脱敏请求参数。
     * 该方法整合了您原始代码中的健壮逻辑。
     *
     * @param joinPoint 切点
     * @param request   HTTP请求
     * @return 序列化后的JSON字符串
     */
    private String serializeAndDesensitizeParams(ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        String requestMethod = request.getMethod();

        // 优先处理Query和Form参数
        Map<String, String[]> parameterMap = request.getParameterMap();
        if (MapUtils.isNotEmpty(parameterMap)) {
            Map<String, Object> paramsToLog = new HashMap<>();
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                paramsToLog.put(entry.getKey(), StringUtils.join(entry.getValue(), ","));
            }
            desensitize(paramsToLog);
            return JSON.toJSONString(paramsToLog);
        }

        // 如果没有Query/Form参数，并且是可能包含Request Body的请求类型
        if (HttpMethod.POST.name().equals(requestMethod) || HttpMethod.PUT.name().equals(requestMethod)) {
            Object[] args = joinPoint.getArgs();
            if (args == null || args.length == 0) {
                return "{}";
            }

            List<Object> serializableArgs = new ArrayList<>();
            for (Object arg : args) {
                if (!isFilterObject(arg)) {
                    serializableArgs.add(arg);
                }
            }

            if (serializableArgs.isEmpty()) {
                return "{}";
            }

            // 如果只有一个可序列化的参数，通常是@RequestBody，我们尝试进行精确的Map脱敏
            if (serializableArgs.size() == 1) {
                try {
                    String jsonBody = JSON.toJSONString(serializableArgs.get(0));
                    // 使用JSONObject（它实现了Map接口）进行操作
                    JSONObject bodyMap = JSON.parseObject(jsonBody);
                    if (bodyMap != null) {
                        desensitize(bodyMap); // 优先使用精确的Map脱敏
                        return bodyMap.toJSONString();
                    }
                } catch (Exception e) {
                    // 如果解析为JSONObject失败（例如，它是一个JSON数组或基本类型），则回退
                    log.warn("无法将单个请求体参数解析为Map进行精确脱敏，将使用字符串替换进行兜底。Error: {}", e.getMessage());
                    String jsonBody = JSON.toJSONString(serializableArgs.get(0));
                    return desensitizeByStringReplace(jsonBody); // 调用备用方案
                }
            }
            // 如果有多个可序列化的参数（例如混合使用@RequestParam和@RequestBody，虽然不常见，但要兼容）
            // 此时将整个参数列表序列化，并使用字符串替换进行脱敏
            String jsonBody = JSON.toJSONString(serializableArgs);
            return desensitizeByStringReplace(jsonBody);
        }

        // 对于GET, DELETE等其他请求类型，如果没有Query参数，则认为无参数
        return "{}";
    }

    /**
     * 判断对象是否应该被过滤，不进行序列化。
     * @param obj 待检查对象
     * @return 是否需要过滤
     */
    private boolean isFilterObject(final Object obj) {
        if (obj == null) {
            return false;
        }
        return obj instanceof MultipartFile || obj instanceof HttpServletRequest || obj instanceof HttpServletResponse || obj instanceof BindingResult;
    }

    /**
     * 对Map进行脱敏 (支持 JSONObject)
     */
    private void desensitize(Map<String, Object> map) {
        if (CollectionUtils.isEmpty(map)) {
            return;
        }
        for (String maskParam : MASK_PARAMS) {
            if (map.containsKey(maskParam)) {
                map.put(maskParam, "******");
            }
        }
    }

    /**
     * 通过字符串替换的方式对JSON字符串进行脱敏。
     * 这是一个备用方案，当参数无法被精确解析为Map时使用。
     * 它使用正则表达式来查找并替换敏感字段的值。
     *
     * @param jsonString 原始的JSON字符串
     * @return 脱敏后的JSON字符串
     */
    private String desensitizeByStringReplace(String jsonString) {
        // 步骤1：检查输入是否为空，避免不必要的操作和空指针异常
        if (StringUtils.isBlank(jsonString)) {
            return "";
        }

        String resultJson = jsonString;

        // 步骤2：遍历所有需要脱敏的关键字
        for (String maskParam : MASK_PARAMS) {
            // 步骤3：为每个关键字构建一个正则表达式
            // 这个正则表达式会匹配类似 "password":"some_value" 这样的模式
            // - `"%s"`: 将被替换为关键字，例如 "password"
            // - `\s*:\s*`: 匹配冒号前后可能存在的任意数量的空白字符（空格、制表符等）
            // - `"`: 匹配值的开始引号
            // - `(.*?)`: 这是一个非贪婪匹配，匹配引号之间的任何字符。这是我们要替换掉的部分。
            // - `"`: 匹配值的结束引号
            String regex = String.format("\"%s\"\\s*:\\s*\"(.*?)\"", maskParam);
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE); // 使用不区分大小写模式，可以匹配 "password", "Password", "PASSWORD" 等

            // 步骤4：构建替换后的字符串
            // 我们将整个匹配到的部分替换为 "password":"******"
            // - `"$1"`: 在正则表达式中，这被称为“捕获组引用”，`$1` 引用的是第一个括号 `()` 中匹配到的内容，也就是关键字本身。
            //   但在这里我们直接使用硬编码的关键字，使逻辑更简单。
            String replacement = String.format("\"%s\":\"******\"", maskParam);

            // 步骤5：执行替换
            Matcher matcher = pattern.matcher(resultJson);
            if (matcher.find()) { // find() 会查找第一个匹配项
                resultJson = matcher.replaceAll(replacement);
            }
        }

        return resultJson;
    }

    /**
     * 字符串截断工具方法
     * @param str 原始字符串
     * @param maxLength 最大长度
     * @return 截断后的字符串
     */
    private String truncate(String str, int maxLength) {
        if (StringUtils.isBlank(str)) {
            return "";
        }
        return str.length() > maxLength ? str.substring(0, maxLength) + "..." : str;
    }

    @PostConstruct
    private void initDi() {
        log.info("############ {} Configuration DI.", this.getClass().getSimpleName().split("\\$\\$")[0]);
    }
}
