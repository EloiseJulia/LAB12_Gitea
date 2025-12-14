package com.movies;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmokeTest {

    @Test
    void ciPipelineSmokeTest() {
        // 这是一个占位测试，用于确保 JUnit 环境配置正确。
        // 只要这个测试通过，Git 流水线的 "Test" 阶段就会变成绿色。
        assertTrue(true, "The CI pipeline environment should be active");
    }
}
