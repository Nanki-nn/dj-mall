package com.dj.mall.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
/** 负载均衡配置项
 * @author jiangnan
 * @version 1.0
 * @date 2023/12/14 22:28
 */
@Data
@ConfigurationProperties(prefix = "spring.cloud.loadbalancer")
public class LoadBalanceProperties {

}
