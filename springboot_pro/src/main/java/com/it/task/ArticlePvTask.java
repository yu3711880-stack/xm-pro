package com.it.task;

import com.it.service.ArticlePvService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 阅读量刷库任务
 * <p>
 * 详情页只往 Redis 里 INCR，真正的 UPDATE 攒到这里统一做，把高频随机写降成低频批量写。
 * fixedDelay（而不是 fixedRate）：上一轮执行完才开始计时，下一轮不会和前一轮重叠。
 * initialDelay 故意留 30 秒，避开启动时连数据库、建连接池的忙期。
 */
@Component
public class ArticlePvTask {

    private static final Logger log = LoggerFactory.getLogger(ArticlePvTask.class);

    @Resource
    private ArticlePvService articlePvService;

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void flushPv() {
        int settled = articlePvService.flush();
        if (settled > 0) {
            log.info("阅读量刷库完成：结算 {} 篇文章", settled);
        }
    }
}
