package com.springboot2.job.xxljob;

import org.springframework.stereotype.Component;

/**
 * @author hhuabin
 * @description
 * @date 2026-12-15 10:38
 */
@Component
public class OrderJobHandler {

    // 任务名称（JobHandler 名称）
    // @XxlJob("cleanExpiredOrderHandler")
    public void cleanExpiredOrderHandler() {

        System.out.println("开始清理过期订单");

        // 调用订单业务 Service
        // orderService.cleanExpiredOrder();

        System.out.println("过期订单清理完成");
    }

}
