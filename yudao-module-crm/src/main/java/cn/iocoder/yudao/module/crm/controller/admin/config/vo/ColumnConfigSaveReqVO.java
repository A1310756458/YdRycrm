package cn.iocoder.yudao.module.crm.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 保存列配置 Request VO
 *
 * @author CRM 定制
 */
@Schema(description = "管理后台 - 保存列配置 Request VO")
@Data
public class ColumnConfigSaveReqVO {

    @Schema(description = "页面标识，例如 crm_customer", requiredMode = Schema.RequiredMode.REQUIRED, example = "crm_customer")
    @NotBlank(message = "页面标识不能为空")
    private String pageKey;

    @Schema(description = "列配置列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "列配置列表不能为空")
    private List<ColumnItemVO> columns;

    /**
     * 单个列配置项
     */
    @Data
    public static class ColumnItemVO {

        @Schema(description = "字段属性名", requiredMode = Schema.RequiredMode.REQUIRED, example = "name")
        @NotBlank(message = "字段属性名不能为空")
        private String prop;

        @Schema(description = "是否显示", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
        private Boolean visible;

        @Schema(description = "排序序号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer order;

    }

}
