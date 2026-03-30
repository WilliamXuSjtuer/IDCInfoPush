package com.idc.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.idc")
@MapperScan("com.idc.**.mapper")
public class IdcAdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(IdcAdminApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  IDC信息管理系统启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
