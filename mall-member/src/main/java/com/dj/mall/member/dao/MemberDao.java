package com.dj.mall.member.dao;

import com.dj.mall.member.entity.MemberEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员
 * 
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:13:32
 */
@Mapper
public interface MemberDao extends BaseMapper<MemberEntity> {
	
}
