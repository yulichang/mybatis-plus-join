package com.github.yulichang.test.join.unit;

import com.github.yulichang.test.join.entity.UserDO;
import com.github.yulichang.test.join.mapper.UserMapper;
import com.github.yulichang.test.util.Reset;
import com.github.yulichang.toolkit.JoinWrappers;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestCheckSqlInjection {

    @Autowired
    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        Reset.reset();
    }

    @Test
    void testCheckSqlInjection() {
        String payload = "id = 1) OR (1=1";   // attacker-controlled column name
        MPJLambdaWrapper<UserDO> ex = JoinWrappers.lambda(UserDO.class)
                .checkSqlInjection()           // parent check ON
                .selectAll(UserDO.class)
                .exists(UserDO.class, sub -> sub // class-callback subquery
                        .selectAll(UserDO.class)
                        .eq(payload, 1));

        try {
            userMapper.selectJoinList(UserDO.class, ex);
        } catch (Exception e) {
            if (e.getMessage().contains("Discovering SQL injection column"))
                return;
        }
        throw new RuntimeException();
    }
}
