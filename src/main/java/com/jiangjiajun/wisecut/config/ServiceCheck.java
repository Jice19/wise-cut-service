package com.jiangjiajun.wisecut.config;

import com.jiangjiajun.wisecut.entity.Project;
import com.jiangjiajun.wisecut.service.ProjectService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("debug")        // ← 只有激活 debug profile 时才创建这个 Bean
public class ServiceCheck implements CommandLineRunner {

    private static final String TEST_NAME = "调试-" + System.currentTimeMillis();

    private final ProjectService projectService;

    public ServiceCheck(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void run(String... args) {
//        Project p = projectService.create(1L, TEST_NAME, "调试用");
//        System.out.println("=== 创建成功 id=" + p.getId() + " name=" + p.getName() + " ===");
//        projectService.listByUser(1L);

        // 用例②：改成已经存在的名字
//        String dupName = "重名测试-" + System.currentTimeMillis();
//
//        // 第一步：造一个叫 dupName 的项目（作为"冲突源"）
//        Project another = projectService.create(1L, dupName, "用例2 准备数据");
//        System.out.println("① 已创建一个项目 id=" + another.getId() + " name=" + another.getName());
//
//        // 第二步：把 id=1 的项目改成同一个名字，应该被拦住
//        projectService.rename(1L, 1L, dupName);
//
//        System.out.println("② 这句不该出现 —— 出现了说明没拦住");

        // 用例③：改成和当前一模一样的名字，应该走"名字没变"那条路，直接返回
//        projectService.rename(1L, 1L, "我的第一个项目");
//
//        System.out.println("③ 通过：改成同名没有报错");

        // 用例④：用"用户 2"的身份，去改 id=1（属于用户 1）的项目
//        projectService.rename(2L, 1L, "越权测试");
//
//        System.out.println("④ 这句不该出现 —— 出现说明越权没被拦住");

    }
}
