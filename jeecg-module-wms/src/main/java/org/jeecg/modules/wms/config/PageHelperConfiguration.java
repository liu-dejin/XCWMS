package org.jeecg.modules.wms.config;

import com.github.pagehelper.PageInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PageHelperConfiguration {

    // 拦截器
    @Bean
    public PageInterceptor pageInterceptor() {
        return new PageInterceptor();
    }
}
