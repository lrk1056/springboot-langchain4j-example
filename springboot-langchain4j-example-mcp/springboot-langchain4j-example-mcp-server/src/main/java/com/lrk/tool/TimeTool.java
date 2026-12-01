package com.lrk.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * 时间工具：演示带可选参数的 MCP 工具。
 */
@Component
public class TimeTool {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Tool("查询指定时区的当前日期和时间，时区留空时默认使用 Asia/Shanghai")
    public String currentDateTime(@P("IANA 时区，如 Asia/Shanghai、UTC、America/New_York；可留空") String timeZone) {
        String zone = (timeZone == null || timeZone.isBlank()) ? "Asia/Shanghai" : timeZone.trim();
        try {
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of(zone));
            return "当前时间（%s）：%s，星期%s".formatted(zone, now.format(FORMATTER), now.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.CHINA));
        } catch (Exception e) {
            return "时区不合法：" + zone + "，请使用 IANA 时区名称，例如 Asia/Shanghai";
        }
    }
}
