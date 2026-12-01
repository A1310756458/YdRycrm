package cn.iocoder.yudao.module.crm.service.config;

import cn.iocoder.yudao.module.crm.controller.admin.config.vo.ColumnConfigRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.config.vo.ColumnConfigSaveReqVO;

/**
 * CRM 列表列配置 Service 接口
 *
 * @author CRM 定制
 */
public interface CrmColumnConfigService {

    /**
     * 保存列配置（upsert：存在则更新，不存在则插入）
     *
     * @param userId  用户编号
     * @param reqVO   配置请求
     */
    void saveColumnConfig(Long userId, ColumnConfigSaveReqVO reqVO);

    /**
     * 获取用户的列配置；无配置时返回 null
     *
     * @param userId   用户编号
     * @param pageKey  页面标识
     * @return 列配置，可能为 null
     */
    ColumnConfigRespVO getColumnConfig(Long userId, String pageKey);

    /**
     * 重置（删除）用户的列配置
     *
     * @param userId   用户编号
     * @param pageKey  页面标识
     */
    void resetColumnConfig(Long userId, String pageKey);

}
