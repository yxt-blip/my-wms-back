package com.itluna.tile.mywmsback.wms.bootstrap;

import com.itluna.tile.mywmsback.wms.service.StagnantItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StagnantItemScheduler {

    @Autowired
    private StagnantItemService stagnantItemService;

    @Value("${stagnant.idle.days:180}")
    private int idleDays;

    // 默认每天凌晨2点运行
    @Scheduled(cron = "0 0/2 * * * ?")
    public void runDailyCheck() {
        log.debug("定时任务开始执行，刷新滞销品数据，闲置天数阈值：{}天", idleDays);
        stagnantItemService.refreshStagnantItems(idleDays);
    }
}
