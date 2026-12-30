package com.ruoyi.quartz.task;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.bussiness.domain.TAppAsset;
import com.ruoyi.bussiness.domain.TAppUser;
import com.ruoyi.bussiness.domain.TMineOrder;
import com.ruoyi.bussiness.domain.TMineOrderDay;
import com.ruoyi.bussiness.domain.setting.FinancialSettlementSetting;
import com.ruoyi.bussiness.domain.setting.Setting;
import com.ruoyi.bussiness.service.ITAppAssetService;
import com.ruoyi.bussiness.service.ITAppUserService;
import com.ruoyi.bussiness.service.ITAppWalletRecordService;
import com.ruoyi.bussiness.service.ITMineOrderDayService;
import com.ruoyi.bussiness.service.ITMineOrderService;
import com.ruoyi.bussiness.service.SettingService;
import com.ruoyi.common.enums.AssetEnum;
import com.ruoyi.common.enums.RecordEnum;
import com.ruoyi.common.enums.SettingEnum;
import com.ruoyi.common.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component("mineFinancialTask")
@Slf4j
public class MineFinancialTask {
    @Resource private SettingService settingService;
    @Resource private ITAppUserService appUserService;
    @Resource private ITAppAssetService assetService;
    @Resource private ITMineOrderService orderService;
    @Resource private ITAppWalletRecordService walletRecordService;
    @Resource private ITMineOrderDayService dayService;
    @Resource private PlatformTransactionManager transactionManager;
    @Value("${spring.quartz.auto-startup:true}")
    private boolean quartzAutoStartup;

    // Quartz 被关闭时只恢复理财结算，避免启动数据库里其他已启用的任务。
    @Scheduled(initialDelay = 60000, fixedDelay = 3600000)
    public void settleWhenQuartzDisabled() {
        if (!quartzAutoStartup) {
            mineFinancialTask();
        }
    }

    public void mineFinancialTask() {
        Setting setting = settingService.get(SettingEnum.FINANCIAL_SETTLEMENT_SETTING.name());
        if (setting == null) {
            log.error("理财结算配置不存在");
            return;
        }
        FinancialSettlementSetting config = JSONUtil.toBean(setting.getSettingValue(), FinancialSettlementSetting.class);
        List<TMineOrder> orders = orderService.list(new LambdaQueryWrapper<TMineOrder>()
                .eq(TMineOrder::getStatus, 0L).eq(TMineOrder::getType, 0L));
        for (TMineOrder order : orders) {
            try {
                new TransactionTemplate(transactionManager).execute(status -> {
                    // 在事务中锁定订单，防止手动执行与定时执行重复入账。
                    TMineOrder locked = orderService.getOne(new LambdaQueryWrapper<TMineOrder>()
                            .eq(TMineOrder::getId, order.getId()).last("FOR UPDATE"));
                    if (locked != null && locked.getStatus() == 0L) {
                        settle(locked, config, new Date());
                    }
                    return null;
                });
            } catch (Exception e) {
                log.error("理财订单结算失败, orderNo={}", order.getOrderNo(), e);
            }
        }
    }

    private void settle(TMineOrder order, FinancialSettlementSetting config, Date now) {
        if (order.getCreateTime() == null || order.getEndTime() == null || order.getDays() == null) {
            throw new IllegalStateException("理财订单期限不完整: " + order.getOrderNo());
        }
        List<TMineOrderDay> days = dayService.list(new LambdaQueryWrapper<TMineOrderDay>()
                .eq(TMineOrderDay::getOrderNo, order.getOrderNo()).eq(TMineOrderDay::getType, 0L));
        int completed = days.size();
        BigDecimal totalEarn = BigDecimal.ZERO;
        for (TMineOrderDay day : days) {
            totalEarn = totalEarn.add(day.getEarn());
        }
        TAppUser user = appUserService.getById(order.getUserId());
        TAppAsset asset = assetService.getAssetByUserIdAndType(order.getUserId(), AssetEnum.FINANCIAL_ASSETS.getCode());
        if (user == null || asset == null) {
            throw new IllegalStateException("理财账户不存在: " + order.getOrderNo());
        }
        // 每满一个购买日产生一次收益；任务中断后按缺失天数补齐，最多计算产品期限。
        int elapsed = 0;
        while (elapsed < order.getDays() && !DateUtils.dateFormatDay(order.getCreateTime(), elapsed + 1).after(now)) {
            elapsed++;
        }
        int type = config.getSettlementType() == null ? 2 : config.getSettlementType();
        for (int dayNumber = completed + 1; dayNumber <= elapsed; dayNumber++) {
            BigDecimal ratio = order.getMinOdds().add(order.getMaxOdds().subtract(order.getMinOdds())
                    .multiply(BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble())))
                    .setScale(4, RoundingMode.UP);
            BigDecimal earn = order.getAmount().multiply(ratio)
                    .divide(BigDecimal.valueOf(100), 6, RoundingMode.UP);
            TMineOrderDay daily = new TMineOrderDay();
            daily.setOrderNo(order.getOrderNo());
            daily.setPlanId(order.getPlanId());
            daily.setAddress(order.getAdress());
            daily.setAmount(order.getAmount());
            daily.setOdds(ratio);
            daily.setEarn(earn);
            daily.setType(0L);
            daily.setStatus(type == 2 ? 2 : 1);
            daily.setCreateTime(DateUtils.dateFormatDay(order.getCreateTime(), dayNumber));
            dayService.save(daily);
            totalEarn = totalEarn.add(earn);
            if (type == 2) {
                credit(order, user, asset, earn, RecordEnum.FINANCIAL_SETTLEMENT);
            }
        }
        boolean expired = !now.before(order.getEndTime());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        boolean payoutDay = type == 1 && config.getSettlementDay() != null
                && calendar.get(Calendar.DAY_OF_MONTH) == config.getSettlementDay();
        if (expired || payoutDay) {
            List<TMineOrderDay> pending = dayService.list(new LambdaQueryWrapper<TMineOrderDay>()
                    .eq(TMineOrderDay::getOrderNo, order.getOrderNo()).eq(TMineOrderDay::getType, 0L)
                    .eq(TMineOrderDay::getStatus, 1));
            BigDecimal payout = BigDecimal.ZERO;
            for (TMineOrderDay day : pending) {
                payout = payout.add(day.getEarn());
                day.setStatus(2);
                dayService.updateById(day);
            }
            if (payout.signum() > 0) {
                credit(order, user, asset, payout, RecordEnum.FINANCIAL_SETTLEMENT);
            }
        }
        if (expired) {
            credit(order, user, asset, order.getAmount(), RecordEnum.FINANCIAL_REDEMPTION);
            order.setStatus(1L);
        }
        order.setAccumulaEarn(totalEarn);
        if (elapsed > completed || expired) {
            order.setSettleTime(now);
        }
        orderService.updateTMineOrder(order);
    }

    private void credit(TMineOrder order, TAppUser user, TAppAsset asset, BigDecimal amount, RecordEnum kind) {
        BigDecimal before = asset.getAvailableAmount();
        asset.setAmout(asset.getAmout().add(amount));
        asset.setAvailableAmount(before.add(amount));
        assetService.updateTAppAsset(asset);
        walletRecordService.generateRecord(order.getUserId(), amount, kind.getCode(), "", order.getOrderNo(),
                kind.getInfo(), before, asset.getAvailableAmount(), asset.getSymbol(), user.getAdminParentIds());
    }

    public void specifiedDateSettlement() {
        mineFinancialTask();
    }
}
