package com.itluna.tile.mywmsback.wms.audit;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.model.AuditLog;
import com.itluna.tile.mywmsback.wms.model.User;
import com.itluna.tile.mywmsback.wms.service.AuditService;
import com.itluna.tile.mywmsback.wms.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Aspect
@Component
public class AuditAspect {

    private static final Logger logger = LoggerFactory.getLogger(AuditAspect.class);

    private final AuditService auditService;
    private final HttpServletRequest request;
    private final AuthService authService;

    public AuditAspect(AuditService auditService, HttpServletRequest request, AuthService authService) {
        this.auditService = auditService;
        this.request = request;
        this.authService = authService;
    }

    // 拦截 controller 包下所有有映射注解的方法（GetMapping/ PostMapping / PutMapping / DeleteMapping / PatchMapping / RequestMapping）
    @Around("within(com.itluna.tile.mywmsback.wms.controller..*) && @annotation(org.springframework.web.bind.annotation.RequestMapping) || within(com.itluna.tile.mywmsback.wms.controller..*) && @annotation(org.springframework.web.bind.annotation.PostMapping) || within(com.itluna.tile.mywmsback.wms.controller..*) && @annotation(org.springframework.web.bind.annotation.PutMapping) || within(com.itluna.tile.mywmsback.wms.controller..*) && @annotation(org.springframework.web.bind.annotation.DeleteMapping) || within(com.itluna.tile.mywmsback.wms.controller..*) && @annotation(org.springframework.web.bind.annotation.PatchMapping)")
    public Object aroundController(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        String[] paramNames = sig.getParameterNames();
        Object[] args = pjp.getArgs();

        Object result = null;
        Throwable thrown = null;
        long start = System.currentTimeMillis();
        try {
            result = pjp.proceed();
            return result;
        } catch (Throwable ex) {
            thrown = ex;
            throw ex;
        } finally {
            long duration = (int) (System.currentTimeMillis() - start);
            try {
                // 仅记录非 GET 的变更操作
                RequestMapping rm = sig.getMethod().getAnnotation(RequestMapping.class);
                PostMapping pm = sig.getMethod().getAnnotation(PostMapping.class);
                PutMapping pum = sig.getMethod().getAnnotation(PutMapping.class);
                DeleteMapping dm = sig.getMethod().getAnnotation(DeleteMapping.class);
                PatchMapping patm = sig.getMethod().getAnnotation(PatchMapping.class);

                String httpMethod = null;
                if (pm != null) httpMethod = "POST";
                else if (pum != null) httpMethod = "PUT";
                else if (dm != null) httpMethod = "DELETE";
                else if (patm != null) httpMethod = "PATCH";
                else if (rm != null && rm.method().length>0) httpMethod = rm.method()[0].name();

                if (httpMethod != null && !"GET".equalsIgnoreCase(httpMethod)) {
                    // 若已有手动记录标记，则跳过自动记录（不要在 finally 中 return）
                    Object already = request.getAttribute("auditRecorded");
                    if (already == null) {
                        AuditLog log = new AuditLog();

                        String token = resolveTokenFromRequest();
                        if (token != null) {
                            User u = authService.validateTokenAndGetUser(token);
                            if (u != null) {
                                log.setUserId(u.getId());
                                log.setUsername(u.getUsername());
                            }
                        }
                        String action = buildActionName(sig, httpMethod);
                        log.setAction(action);
                        String resourceType = pjp.getTarget().getClass().getSimpleName().replace("Controller", "");
                        log.setResourceType(resourceType);

                        // 尝试从参数中获取 resourceId
                        String resourceId = findIdArgument(paramNames, args);
                        // 若未从参数获取到，则尝试从方法返回值 result 中提取 id
                        if ((resourceId == null || resourceId.isBlank()) && result != null) {
                            String fromResult = extractIdFromResult(result);
                            if (fromResult != null && !fromResult.isBlank()) resourceId = fromResult;
                        }
                        log.setResourceId(resourceId);

                        // request payload: serialize args (exclude HttpServletRequest/Response)
                        String payload = Arrays.stream(args == null ? new Object[0] : args)
                                .filter(a -> !(a instanceof HttpServletRequest))
                                .map(a -> a == null ? "null" : a.toString())
                                .collect(Collectors.joining(","));
                        log.setRequestPayload(payload);
                        log.setIp(request.getRemoteAddr());
                        log.setUserAgent(request.getHeader("User-Agent"));
                        log.setDurationMs((int) duration);
                        if (thrown != null) log.setResult("ERROR: " + thrown.getClass().getSimpleName() + ": " + thrown.getMessage());
                        else log.setResult("OK");
                        log.setCreatedAt(LocalDateTime.now());
                        auditService.record(log);
                    }
                }
            } catch (Exception ex) {
                // don't block main flow
                logger.error("audit aspect failed", ex);
            }
        }
    }

    private String extractIdFromResult(Object result) {
        try {
            if (result instanceof ApiResponse) {
                Object data = ((ApiResponse<?>) result).getData();
                return extractIdFromObject(data);
            }
            return extractIdFromObject(result);
        } catch (Exception ex) {
            return null;
        }
    }

    private String extractIdFromObject(Object obj) {
        if (obj == null) return null;
        try {
            if (obj instanceof Map) {
                Map<?, ?> m = (Map<?, ?>) obj;
                if (m.containsKey("id")) return String.valueOf(m.get("id"));
                if (m.containsKey("resourceId")) return String.valueOf(m.get("resourceId"));
                if (m.containsKey("orderNo")) return String.valueOf(m.get("orderNo"));
            }
            // try common getters: getId, getIdStr, getOrderNo
            try {
                Method gm = obj.getClass().getMethod("getId");
                Object id = gm.invoke(obj);
                if (id != null) return id.toString();
            } catch (NoSuchMethodException ignored) {}
            try {
                Method gm2 = obj.getClass().getMethod("getOrderNo");
                Object id2 = gm2.invoke(obj);
                if (id2 != null) return id2.toString();
            } catch (NoSuchMethodException ignored) {}
        } catch (IllegalAccessException | InvocationTargetException ex) {
            return null;
        }
        return null;
    }

    private String findIdArgument(String[] paramNames, Object[] args) {
        if (paramNames == null || args == null) return null;
        for (int i = 0; i < paramNames.length && i < args.length; i++) {
            String n = paramNames[i];
            if (n == null) continue;
            if (n.equalsIgnoreCase("id") || n.equalsIgnoreCase("orderNo") || n.equalsIgnoreCase("resourceId") || n.equalsIgnoreCase("order_no")) {
                Object v = args[i];
                return v == null ? null : v.toString();
            }
        }
        return null;
    }

    private String buildActionName(MethodSignature sig, String httpMethod) {
        String controller = pjpTargetControllerName(sig);
        String method = sig.getMethod().getName();
        return controller.toUpperCase() + "_" + method.toUpperCase() + "_" + httpMethod;
    }

    private String pjpTargetControllerName(MethodSignature sig) {
        String cname = sig.getDeclaringType().getSimpleName();
        return cname.replace("Controller", "");
    }

    private String resolveTokenFromRequest() {
        String auth = request.getHeader("Authorization");
        String alt = request.getHeader("X-Auth-Token");
        if (auth != null && auth.startsWith("Bearer ")) return auth.substring(7);
        if (alt != null && !alt.isBlank()) return alt;
        return null;
    }
}
