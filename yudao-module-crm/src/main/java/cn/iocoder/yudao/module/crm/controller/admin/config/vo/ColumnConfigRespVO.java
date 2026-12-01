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

    @Schema(description = "列配置列表")
    private List<ColumnItemVO> columns;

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
