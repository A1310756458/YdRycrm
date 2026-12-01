package cn.iocoder.yudao.module.crm.dal.mysql.config;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.config.CrmColumnConfigDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * CRM 列表列配置 Mapper
 *
 * @author CRM 定制
 */
@Mapper
public interface CrmColumnConfigMapper extends BaseMapperX<CrmColumnConfigDO> {

    /**
     * 根据用户编号 + 页面标识查询配置
     */
    default CrmColumnConfigDO selectByUserIdAndPageKey(Long userId, String pageKey) {
        return selectOne(new LambdaQueryWrapperX<CrmColumnConfigDO>()
                .eq(CrmColumnConfigDO::getUserId, userId)
                .eq(CrmColumnConfigDO::getPageKey, pageKey));
    }

    /**
     * 删除某用户某页面的配置
     */
    default int deleteByUserIdAndPageKey(Long userId, String pageKey) {
        return delete(new LambdaQueryWrapperX<CrmColumnConfigDO>()
                .eq(CrmColumnConfigDO::getUserId, userId)
                .eq(CrmColumnConfigDO::getPageKey, pageKey));
    }

}
