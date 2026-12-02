package cn.iocoder.yudao.module.crm.dal.dataobject.config;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * CRM 列表列配置 DO
 *
 * 每个用户、每个页面一条配置，columns 以 JSON 存储列顺序与显隐。
 *
 * @author CRM 定制
 */
@TableName("crm_column_config")
@KeySequence("crm_column_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmColumnConfigDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 用户编号
     */
    private Long userId;

    /**
     * 页面标识，例如 crm_customer / crm_business
     */
    private String pageKey;

    /**
     * 列配置 JSON，格式：[{"prop":"name","visible":true,"order":1},...]
     */
    private String columnsJson;

    /**
     * 个人配置是否采用管理员全局配置
     *
     * true - 使用全局配置；false - 使用个人配置
     * 全局配置的 userId 固定为 0，该字段无业务含义
     */
    private Boolean useGlobal;

}
