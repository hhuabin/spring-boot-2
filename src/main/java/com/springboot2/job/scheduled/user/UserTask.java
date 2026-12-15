package com.springboot2.job.scheduled.user;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author hhuabin
 * @description
 * @date 2026-12-15 9:33
 */
@Component
public class UserTask {

    // 30s 执行一次定时任务
    @Scheduled(
            cron = "0/30 * * * * ?",
            zone = "Asia/Shanghai"
    )
    public void executeUserTask() {

        System.out.println("执行 SpringTask 定时任务 Scheduled（30s 一次）");

    }
}
