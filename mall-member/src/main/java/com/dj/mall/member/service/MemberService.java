package com.dj.mall.member.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.member.entity.MemberEntity;
import com.dj.mall.member.exception.PhoneException;
import com.dj.mall.member.exception.UsernameException;
import com.dj.mall.member.vo.MemberUserLoginVo;
import com.dj.mall.member.vo.MemberUserRegisterVo;
import com.dj.mall.member.vo.SocialUser;
import java.util.Map;

/**
 * 会员
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:13:32
 */
public interface MemberService extends IService<MemberEntity> {

    PageUtils queryPage(Map<String, Object> params);

    void register(MemberUserRegisterVo vo);

    /**
     * 判断邮箱是否重复
     * @param phone
     * @return
     */
    void checkPhoneUnique(String phone) throws PhoneException;
    /**
     * 判断用户名是否重复
     * @param userName
     * @return
     */
    void checkUserNameUnique(String userName) throws UsernameException;


    /**
     * 用户登录
     * @param vo
     * @return
     */
    MemberEntity login(MemberUserLoginVo vo);


    /**
     * 社交用户的登录
     * @param socialUser
     * @return
     */
    MemberEntity login(SocialUser socialUser) throws Exception;



}

