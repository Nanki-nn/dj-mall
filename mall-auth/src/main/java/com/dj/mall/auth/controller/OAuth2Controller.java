package com.dj.mall.auth.controller;

import static com.dj.mall.common.constant.AuthServerConstant.LOGIN_USER;

import com.alibaba.fastjson.TypeReference;
import com.dj.mall.auth.feign.MemberFeignService;
import com.dj.mall.auth.vo.SocialUser;
import com.dj.mall.common.utils.JsonUtil;
import com.dj.mall.common.utils.R;
import com.dj.mall.common.vo.MemberResponseVo;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

/**
 * @Description: 处理社交登录请求
 **/
@Slf4j
@Controller
public class OAuth2Controller {

    private final MemberFeignService memberFeignService;
    private final RestTemplate restTemplate;
    @Autowired
    public OAuth2Controller(MemberFeignService memberFeignService, RestTemplate restTemplate) {
        this.memberFeignService = memberFeignService;
        this.restTemplate = restTemplate;
    }

    @GetMapping(value = "/oauth2.0/gitee/success")
    public String gitee(@RequestParam("code") String code, HttpSession session) throws Exception {

        ResponseEntity<String> responseEntity = getAccessToken(code, restTemplate);

        //2、处理
        if (responseEntity.getStatusCode().value() == 200) {

            JsonNode jsonNode = JsonUtil.toJsonNode(responseEntity.getBody());
            //获取到了access_token,转为通用社交登录对象
            SocialUser socialUser = new SocialUser();
            socialUser.setAccess_token(jsonNode.get("access_token").asText());
            //知道了哪个社交用户
            //1）、当前用户如果是第一次进网站，自动注册进来（为当前社交用户生成一个会员信息，以后这个社交账号就对应指定的会员）
            //登录或者注册这个社交用户
            //调用远程服务
            R oauthLogin = memberFeignService.oauthLogin(socialUser);
            if (oauthLogin.getCode() == 0) {
                MemberResponseVo data = oauthLogin.getData("data", new TypeReference<MemberResponseVo>() {
                });
                log.info("登录成功：用户信息：{}", data.toString());

                //1、第一次使用session，命令浏览器保存卡号，JSESSIONID这个cookie
                //以后浏览器访问哪个网站就会带上这个网站的cookie
                //TODO 1、默认发的令牌。当前域（解决子域session共享问题）
                //TODO 2、使用JSON的序列化方式来序列化对象到Redis中
                session.setAttribute(LOGIN_USER, data);

                //2、登录成功跳回首页
                return "redirect:http://localhost:7004/";
            } else {
                return "redirect:http://localhost:8899/login.html";
            }
        } else {
            return "redirect:http://localhost:8899/login.html";
        }

    }

    private static ResponseEntity<String> getAccessToken(String code, RestTemplate restTemplate) {
        // 设置要调用的第三方接口的 URL
        String apiUrl = "https://gitee.com/oauth/token";

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 设置请求体数据（示例数据）
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("client_id", "88dcee8bbc7707e0630fb5726a46e7570fac54449f8a96d4a7c945676fbb5608");
        requestBody.put("client_secret", "139a4ad3cfa6c9578093b981581ef2f2036426c064ed95308934a6bdda4413a9");
        requestBody.put("grant_type", "authorization_code");
        requestBody.put("redirect_uri", "http://localhost:8899/oauth2.0/gitee/success");
        requestBody.put("code", code);

        // 创建 HttpEntity 封装请求头和请求体
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        // 发送 POST 请求并获取响应数据
        return restTemplate.postForEntity(apiUrl, request, String.class);
    }

}
