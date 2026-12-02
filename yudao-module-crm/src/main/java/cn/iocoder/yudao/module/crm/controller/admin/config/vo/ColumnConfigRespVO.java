package cn.iocoder.yudao.module.crm.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 获取列配置 Response VO
 *
 * @author CRM 定制
 */
@Schema(description = "管理后台 - 获取列配置 Response VO")
@Data
public class ColumnConfigRespVO {

    @Schema(description = "页面标识", example = "crm_customer")
    private String pageKey;

    @Schema(description = "列配置列表（按用户实际生效的配置返回）")
    private List<ColumnItemVO> columns;

    @Schema(description = "生效配置来源：global-全局，personal-个人，default-系统默认", example = "global")
    private String mode;

    @Schema(description = "当前用户是否采用管理员全局配置", example = "true")
    private Boolean useGlobal;

    @Schema(description = "是否存在管理员全局配置", example = "true")
    private Boolean hasGlobal;

    @Schema(description = "当前用户是否保存过个人配置", example = "false")
    private Boolean hasPersonal;

    @Schema(description = "当前用户是否可以编辑全局配置", example = "false")
    private Boolean globalEditable;

    /**
     * 单个列配置项
     */
    @Data
    public static class ColumnItemVO {

        @Schema(description = "字段属性名", example = "name")
        private String prop;

        @Schema(description = "是否显示", example = "true")
        private Boolean visible;

        @Schema(description = "排序序号", example = "1")
        private Integer order;

    }

}
