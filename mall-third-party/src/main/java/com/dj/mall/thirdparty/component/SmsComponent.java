package com.dj.mall.thirdparty.component;


import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teautil.models.RuntimeOptions;
import com.dj.mall.thirdparty.config.SmsClientConfig;
import lombok.Data;
import org.springframework.stereotype.Component;


@Data
@Component
public class SmsComponent {


    private final SmsClientConfig smsClientConfig;

    public void sendCode(String phone, String code) {
        RuntimeOptions runtime = new RuntimeOptions();
        com.aliyun.dysmsapi20170525.models.SendSmsRequest sendSmsRequest = new com.aliyun.dysmsapi20170525.models.SendSmsRequest()
                .setSignName("dj电商系统认证")
                .setTemplateCode("SMS_464315443")
                .setPhoneNumbers(phone)
                .setTemplateParam("{\"code\":\""+code+"\"}");
        Client smsClient = null;
        try {
            smsClient = smsClientConfig.createClient();
            SendSmsResponse sendSmsResponse =  smsClient.sendSmsWithOptions(sendSmsRequest, runtime);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
