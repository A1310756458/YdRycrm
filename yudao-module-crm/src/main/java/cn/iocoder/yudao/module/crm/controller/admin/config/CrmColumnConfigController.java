package cn.iocoder.yudao.module.crm.controller.admin.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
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
 * 个人列配置属于用户视图偏好，只要登录即可使用；
 * 全局列配置属于管理操作，需要管理员权限。
 *
 * @author CRM 定制
 */
@Tag(name = "管理后台 - CRM 列表列配置")
@RestController
@RequestMapping("/crm/column-config")
@Validated
public class CrmColumnConfigController {

    /**
     * 全局配置权限标识：管理员具备该权限，普通员工不具备。
     */
    public static final String GLOBAL_SAVE_PERMISSION = "crm:column-config:global:save";

    @Resource
    private CrmColumnConfigService columnConfigService;

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @PostMapping("/save")
    @Operation(summary = "保存个人列配置")
    public CommonResult<Boolean> saveColumnConfig(@Valid @RequestBody ColumnConfigSaveReqVO reqVO) {
        // 用户编号从登录上下文获取，不接受前端传入，避免越权
        columnConfigService.saveColumnConfig(getLoginUserId(), reqVO);
        return success(true);
    }

    @PostMapping("/global/save")
    @Operation(summary = "保存管理员全局列配置")
    @PreAuthorize("@ss.hasPermission('crm:column-config:global:save')")
    public CommonResult<Boolean> saveGlobalColumnConfig(@Valid @RequestBody ColumnConfigSaveReqVO reqVO) {
        columnConfigService.saveGlobalColumnConfig(reqVO);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得实际生效的列配置")
    @Parameter(name = "pageKey", description = "页面标识", required = true, example = "crm_customer")
    public CommonResult<ColumnConfigRespVO> getColumnConfig(@RequestParam("pageKey") String pageKey) {
        boolean globalEditable = securityFrameworkService.hasPermission(GLOBAL_SAVE_PERMISSION);
        return success(columnConfigService.getColumnConfig(getLoginUserId(), pageKey, globalEditable));
    }

    @PostMapping("/mode")
    @Operation(summary = "切换当前用户是否采用全局列配置")
    @Parameter(name = "pageKey", description = "页面标识", required = true, example = "crm_customer")
    @Parameter(name = "useGlobal", description = "是否采用全局配置", required = true, example = "true")
    public CommonResult<Boolean> setUseGlobal(@RequestParam("pageKey") String pageKey,
                                              @RequestParam("useGlobal") Boolean useGlobal) {
        columnConfigService.setUseGlobal(getLoginUserId(), pageKey, useGlobal);
        return success(true);
    }

    @DeleteMapping("/reset")
    @Operation(summary = "重置个人列配置，重新采用全局或默认配置")
    @Parameter(name = "pageKey", description = "页面标识", required = true, example = "crm_customer")
    public CommonResult<Boolean> resetColumnConfig(@RequestParam("pageKey") String pageKey) {
        columnConfigService.resetColumnConfig(getLoginUserId(), pageKey);
        return success(true);
    }

    @DeleteMapping("/global/reset")
    @Operation(summary = "重置管理员全局列配置")
    @Parameter(name = "pageKey", description = "页面标识", required = true, example = "crm_customer")
    @PreAuthorize("@ss.hasPermission('crm:column-config:global:save')")
    public CommonResult<Boolean> resetGlobalColumnConfig(@RequestParam("pageKey") String pageKey) {
        columnConfigService.resetGlobalColumnConfig(pageKey);
        return success(true);
    }

}
