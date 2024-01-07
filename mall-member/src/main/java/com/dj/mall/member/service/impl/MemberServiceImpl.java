package com.dj.mall.member.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dj.mall.common.utils.JsonUtil;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.common.utils.Query;
import com.dj.mall.member.dao.MemberDao;
import com.dj.mall.member.dao.MemberLevelDao;
import com.dj.mall.member.entity.MemberEntity;
import com.dj.mall.member.entity.MemberLevelEntity;
import com.dj.mall.member.exception.PhoneException;
import com.dj.mall.member.exception.UsernameException;
import com.dj.mall.member.service.MemberService;
import com.dj.mall.member.vo.MemberUserLoginVo;
import com.dj.mall.member.vo.MemberUserRegisterVo;
import com.dj.mall.member.vo.SocialUser;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Date;
import java.util.Map;
import javax.annotation.Resource;
import org.apache.commons.lang.StringUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


@Service("memberService")
public class MemberServiceImpl extends ServiceImpl<MemberDao, MemberEntity> implements MemberService {


    private final RestTemplate restTemplate;

    @Resource
    private MemberLevelDao memberLevelDao;

    public MemberServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<MemberEntity> page = this.page(
                new Query<MemberEntity>().getPage(params),
                new QueryWrapper<MemberEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public void register(MemberUserRegisterVo vo) {
        MemberEntity memberEntity = new MemberEntity();

        //设置默认等级
        MemberLevelEntity levelEntity = memberLevelDao.getDefaultLevel();
        memberEntity.setLevelId(levelEntity.getId());

        //设置其它的默认信息
        //检查用户名和手机号是否唯一。感知异常，异常机制
        checkPhoneUnique(vo.getPhone());
        checkUserNameUnique(vo.getUserName());

        memberEntity.setNickname(vo.getUserName());
        memberEntity.setUsername(vo.getUserName());
        //密码进行MD5加密
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        String encode = bCryptPasswordEncoder.encode(vo.getPassword());
        memberEntity.setPassword(encode);
        memberEntity.setMobile(vo.getPhone());
        memberEntity.setGender(0);
        memberEntity.setCreateTime(new Date());

        //保存数据
        this.baseMapper.insert(memberEntity);
    }


    @Override
    public void checkPhoneUnique(String phone) throws PhoneException {

        Integer phoneCount = this.baseMapper.selectCount(new QueryWrapper<MemberEntity>().eq("mobile", phone));

        if (phoneCount > 0) {
            throw new PhoneException();
        }

    }

    @Override
    public void checkUserNameUnique(String userName) throws UsernameException {
        Integer usernameCount = this.baseMapper.selectCount(new QueryWrapper<MemberEntity>().eq("username", userName));

        if (usernameCount > 0) {
            throw new UsernameException();
        }
    }

    @Override
    public MemberEntity login(MemberUserLoginVo vo) {

        String loginAccount = vo.getAccount();
        String password = vo.getPassword();

        //1、去数据库查询 SELECT * FROM ums_member WHERE username = ? OR mobile = ?
        MemberEntity memberEntity = this.baseMapper.selectOne(new QueryWrapper<MemberEntity>()
                .eq("username", loginAccount).or().eq("mobile", loginAccount));

        if (memberEntity == null) {
            //登录失败
            return null;
        } else {
            //获取到数据库里的password
            String password1 = memberEntity.getPassword();
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            //进行密码匹配
            boolean matches = passwordEncoder.matches(password, password1);
            if (matches) {
                //登录成功
                return memberEntity;
            }
        }

        return null;
    }

    @Override
    public MemberEntity login(SocialUser socialUser) throws Exception {
        //查询当前社交用户的社交账号信息
        JsonNode giteeUserInfo = getGiteeUserInfo(socialUser.getAccess_token(), restTemplate);
        String uid = giteeUserInfo.get("id").asText();

        MemberEntity memberEntity = null;
        if (StringUtils.isNotBlank(uid)){
            //1、判断当前社交用户是否已经登录过系统
            memberEntity = baseMapper.selectOne(new QueryWrapper<MemberEntity>().eq("social_uid", uid));
        }

        if (memberEntity != null) {
            //这个用户已经注册过
            //更新用户的访问令牌的时间和access_token
            MemberEntity update = new MemberEntity();
            update.setId(memberEntity.getId());
            update.setAccessToken(socialUser.getAccess_token());
            update.setExpiresIn(socialUser.getExpires_in());
            baseMapper.updateById(update);
            memberEntity.setAccessToken(socialUser.getAccess_token());
            memberEntity.setExpiresIn(socialUser.getExpires_in());
            return memberEntity;
        } else {
            //2、没有查到当前社交用户对应的记录我们就需要注册一个
                MemberEntity register = new MemberEntity();
                register.setNickname(giteeUserInfo.get("name").asText());
                register.setHeader(giteeUserInfo.get("avatar_url").asText());
                register.setCreateTime(new Date());
                register.setSocialUid(uid);
                register.setAccessToken(socialUser.getAccess_token());
                register.setExpiresIn(socialUser.getExpires_in());
                //把用户信息插入到数据库中
                baseMapper.insert(register);
            return register;
        }
    }


    /**
     * 调用gitte获取用户信息
     * @param accessToken
     * @param restTemplate
     * @return
     */
    private static JsonNode getGiteeUserInfo(String accessToken , RestTemplate restTemplate) {
      
        String apiUrl = "https://gitee.com/api/v5/user";
        // 构建 URL，包含请求参数
        String fullUrl = apiUrl + "?access_token=" + accessToken ;

        // 发送 GET 请求并获取响应数据（getForObject 方法）
         String forObject = restTemplate.getForObject(fullUrl, String.class);


        return JsonUtil.toJsonNode(forObject);
    }



}