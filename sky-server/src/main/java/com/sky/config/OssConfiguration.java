package com.sky.config;

import com.sky.properties.AliOssProperties;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ClassName: OssConfiguration
 * Description:  配置类，用于创建AliOssUtil对象
 *
 * @Author lyt
 * @Create 2024/9/14 17:30
 * @Version 1.0
 */
@Configuration
@Slf4j
public class OssConfiguration {

    // AliOssProperties对象是有属性值的，因为配置了@ConfigurationProperties(prefix = "sky.alioss")
    @Bean
    @ConditionalOnMissingBean
    public AliOssUtil aliOssUtil(AliOssProperties aliOssProperties){
        log.info("创建AliOssUtil，文件上传对象,{}",aliOssProperties);
        return new AliOssUtil(aliOssProperties.getEndpoint(),
                aliOssProperties.getAccessKeyId(),
                aliOssProperties.getAccessKeySecret(),
                aliOssProperties.getBucketName());
    }
}
