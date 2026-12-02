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
     * 保存当前用户的个人列配置（upsert：存在则更新，不存在则插入）
     *
     * @param userId 用户编号
     * @param reqVO  配置请求
     */
    void saveColumnConfig(Long userId, ColumnConfigSaveReqVO reqVO);

    /**
     * 保存管理员全局列配置（userId 固定为 0）
     *
     * @param reqVO 配置请求
     */
    void saveGlobalColumnConfig(ColumnConfigSaveReqVO reqVO);

    /**
     * 获取当前用户实际生效的列配置，并附带全局/个人模式信息
     *
     * @param userId        用户编号
     * @param pageKey       页面标识
     * @param globalEditable 当前用户是否可编辑全局配置
     * @return 列配置，可能为 null，由前端使用默认列
     */
    ColumnConfigRespVO getColumnConfig(Long userId, String pageKey, boolean globalEditable);

    /**
     * 兼容旧调用：不返回全局模式信息
     *
     * @param userId  用户编号
     * @param pageKey 页面标识
     * @return 列配置，可能为 null
     */
    ColumnConfigRespVO getColumnConfig(Long userId, String pageKey);

    /**
     * 切换当前用户是否采用全局配置
     *
     * @param userId    用户编号
     * @param pageKey   页面标识
     * @param useGlobal 是否采用全局配置
     */
    void setUseGlobal(Long userId, String pageKey, Boolean useGlobal);

    /**
     * 重置（删除）当前用户的个人列配置，重新采用全局或系统默认配置
     *
     * @param userId  用户编号
     * @param pageKey 页面标识
     */
    void resetColumnConfig(Long userId, String pageKey);

    /**
     * 重置管理员某个页面的全局列配置
     *
     * @param pageKey 页面标识
     */
    void resetGlobalColumnConfig(String pageKey);

}
