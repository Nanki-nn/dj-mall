package com.dj.mall.gateway.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;

/** 自定义负载均衡自动配置
 * @author jiangnan
 * @version 1.0
 * @date 2023/12/14 22:49
 */
@LoadBalancerClients(defaultConfiguration = IpLoadBalanceClientConfiguration.class)
public class IpLoadBalanceAutoConfiguration {

}
