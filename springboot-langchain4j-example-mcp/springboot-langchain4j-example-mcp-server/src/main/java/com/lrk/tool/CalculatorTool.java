package com.lrk.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * 计算器工具：演示多个入参、数值类型以及错误返回。
 */
@Component
public class CalculatorTool {

    @Tool("计算两个数字的和")
    public String add(@P("被加数") double a, @P("加数") double b) {
        return format(BigDecimal.valueOf(a).add(BigDecimal.valueOf(b)));
    }

    @Tool("计算两个数字的差，返回 a - b")
    public String subtract(@P("被减数") double a, @P("减数") double b) {
        return format(BigDecimal.valueOf(a).subtract(BigDecimal.valueOf(b)));
    }

    @Tool("计算两个数字的乘积")
    public String multiply(@P("被乘数") double a, @P("乘数") double b) {
        return format(BigDecimal.valueOf(a).multiply(BigDecimal.valueOf(b)));
    }

    @Tool("计算两个数字的商，返回 a / b；除数为 0 时返回错误说明")
    public String divide(@P("被除数") double a, @P("除数，不能为 0") double b) {
        if (b == 0) {
            return "计算失败：除数不能为 0";
        }
        return format(BigDecimal.valueOf(a).divide(BigDecimal.valueOf(b), MathContext.DECIMAL64));
    }

    private String format(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
