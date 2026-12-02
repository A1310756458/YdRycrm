package cn.iocoder.yudao.module.crm.dal.mysql.config;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.config.CrmColumnConfigDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * CRM 列表列配置 Mapper
 *
 * @author CRM 定制
 */
@Mapper
public interface CrmColumnConfigMapper extends BaseMapperX<CrmColumnConfigDO> {

    /**
     * 根据用户编号 + 页面标识查询未删除配置
     */
    default CrmColumnConfigDO selectByUserIdAndPageKey(Long userId, String pageKey) {
        return selectOne(new LambdaQueryWrapperX<CrmColumnConfigDO>()
                .eq(CrmColumnConfigDO::getUserId, userId)
                .eq(CrmColumnConfigDO::getPageKey, pageKey));
    }

    /**
     * 查询包含逻辑删除记录的配置。
     *
     * 列配置表有唯一键 (user_id, page_key)，逻辑删除记录仍会占用唯一键，
     * 保存时需要感知这些记录，避免插入时撞唯一键。
     */
    @Select("SELECT * FROM crm_column_config WHERE user_id = #{userId} AND page_key = #{pageKey} LIMIT 1")
    CrmColumnConfigDO selectAnyByUserIdAndPageKey(@Param("userId") Long userId, @Param("pageKey") String pageKey);

    /**
     * 物理删除某用户某页面的配置，避免逻辑删除记录占用唯一键。
     */
    @Delete("DELETE FROM crm_column_config WHERE user_id = #{userId} AND page_key = #{pageKey}")
    int deletePhysicalByUserIdAndPageKey(@Param("userId") Long userId, @Param("pageKey") String pageKey);

    /**
     * 逻辑删除某用户某页面的配置（保留用于兼容旧调用）。
     */
    default int deleteByUserIdAndPageKey(Long userId, String pageKey) {
        return delete(new LambdaQueryWrapperX<CrmColumnConfigDO>()
                .eq(CrmColumnConfigDO::getUserId, userId)
                .eq(CrmColumnConfigDO::getPageKey, pageKey));
    }

}
