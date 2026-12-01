package cn.iocoder.yudao.module.crm.controller.admin.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.crm.controller.admin.config.vo.ColumnConfigRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.config.vo.ColumnConfigSaveReqVO;
import cn.iocoder.yudao.module.crm.service.config.CrmColumnConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理后台 - CRM 列表列配置
 *
 * @author CRM 定制
 */
@Tag(name = "管理后台 - CRM 列表列配置")
@RestController
@RequestMapping("/crm/column-config")
@Validated
public class CrmColumnConfigController {

    @Resource
    private CrmColumnConfigService columnConfigService;

    @PostMapping("/save")
    @Operation(summary = "保存列配置")
    @PreAuthorize("@ss.hasPermission('crm:column-config:save')")
    public CommonResult<Boolean> saveColumnConfig(@Valid @RequestBody ColumnConfigSaveReqVO reqVO) {
        // 用户编号从登录上下文获取，不接受前端传入，避免越权
        columnConfigService.saveColumnConfig(getLoginUserId(), reqVO);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得列配置")
    @Parameter(name = "pageKey", description = "页面标识", required = true, example = "crm_customer")
    @PreAuthorize("@ss.hasPermission('crm:column-config:query')")
    public CommonResult<ColumnConfigRespVO> getColumnConfig(@RequestParam("pageKey") String pageKey) {
        return success(columnConfigService.getColumnConfig(getLoginUserId(), pageKey));
    }

    @DeleteMapping("/reset")
    @Operation(summary = "重置列配置")
    @Parameter(name = "pageKey", description = "页面标识", required = true, example = "crm_customer")
    @PreAuthorize("@ss.hasPermission('crm:column-config:reset')")
    public CommonResult<Boolean> resetColumnConfig(@RequestParam("pageKey") String pageKey) {
        columnConfigService.resetColumnConfig(getLoginUserId(), pageKey);
        return success(true);
    }

}
