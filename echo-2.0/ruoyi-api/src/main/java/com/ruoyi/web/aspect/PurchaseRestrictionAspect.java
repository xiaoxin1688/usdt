package com.ruoyi.web.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.ruoyi.bussiness.domain.TAppUser;
import com.ruoyi.bussiness.service.ITAppUserService;
import com.ruoyi.common.core.domain.AjaxResult;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Aspect
@Component
public class PurchaseRestrictionAspect {
    private static final Set<String> PURCHASE_PATHS = new HashSet<>(Arrays.asList(
            "/api/secondContractOrder/createSecondContractOrder",
            "/api/currency/order/submit",
            "/api/contract/order/submit",
            "/api/mingOrder/submit",
            "/api/financial/submit",
            "/api/ownCoinOrder/createOrder",
            "/api/ownCoinOrder/placing",
            "/api/texchange/currencyExchange",
            "/api/nftOrder"
    ));

    @Resource
    private ITAppUserService appUserService;

    @Around("execution(public * com.ruoyi.web.controller.bussiness.*.*(..))")
    public Object checkPurchase(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String path = request.getRequestURI().substring(request.getContextPath().length());
            if ("POST".equals(request.getMethod()) && PURCHASE_PATHS.contains(path) && StpUtil.isLogin()) {
                TAppUser user = appUserService.selectTAppUserByUserId(StpUtil.getLoginIdAsLong());
                if (user != null && Integer.valueOf(1).equals(user.getPurchaseDisabled())) {
                    return AjaxResult.error("账户已被冻结，请联系客服。");
                }
            }
        }
        return joinPoint.proceed();
    }
}
