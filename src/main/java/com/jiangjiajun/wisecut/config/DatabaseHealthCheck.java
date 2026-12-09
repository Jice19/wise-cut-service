package com.jiangjiajun.wisecut.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
public class DatabaseHealthCheck implements CommandLineRunner {

    private final DataSource dataSource;

    public DatabaseHealthCheck(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("数据库连接成功 → " + connection.getMetaData().getURL());
            System.out.println("当前用户 → " + connection.getMetaData().getUserName());
        }
    }
}
