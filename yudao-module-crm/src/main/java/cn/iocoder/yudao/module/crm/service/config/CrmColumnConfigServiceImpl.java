package cn.iocoder.yudao.module.crm.service.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.module.crm.controller.admin.config.vo.ColumnConfigRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.config.vo.ColumnConfigSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.config.CrmColumnConfigDO;
import cn.iocoder.yudao.module.crm.dal.mysql.config.CrmColumnConfigMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;

/**
 * CRM 列表列配置 Service 实现类
 *
 * @author CRM 定制
 */
@Service
@Validated
public class CrmColumnConfigServiceImpl implements CrmColumnConfigService {

    /**
     * 全局配置的虚拟用户编号。真实用户编号从 1 开始，0 专用于管理员全局配置。
     */
    private static final Long GLOBAL_USER_ID = 0L;

    @Resource
    private CrmColumnConfigMapper columnConfigMapper;

    @Override
    public void saveColumnConfig(Long userId, ColumnConfigSaveReqVO reqVO) {
        // 个人配置：保存后即改为使用个人配置
        saveConfig(userId, reqVO, Boolean.FALSE);
    }

    @Override
    public void saveGlobalColumnConfig(ColumnConfigSaveReqVO reqVO) {
        // 全局配置：userId 固定为 0
        saveConfig(GLOBAL_USER_ID, reqVO, Boolean.FALSE);
    }

    @Override
    public ColumnConfigRespVO getColumnConfig(Long userId, String pageKey, boolean globalEditable) {
        CrmColumnConfigDO personal = columnConfigMapper.selectByUserIdAndPageKey(userId, pageKey);
        CrmColumnConfigDO global = columnConfigMapper.selectByUserIdAndPageKey(GLOBAL_USER_ID, pageKey);
        // 管理员始终使用全局配置，忽略历史遗留的个人配置，避免旧数据覆盖全局配置
        boolean useGlobal = globalEditable || personal == null || Boolean.TRUE.equals(personal.getUseGlobal());

        CrmColumnConfigDO effective = globalEditable ? global : (useGlobal ? global : personal);
        ColumnConfigRespVO respVO = buildResp(pageKey, effective);
        if (respVO == null) {
            // 没有生效配置时也需要把模式信息返回给前端
            respVO = new ColumnConfigRespVO();
            respVO.setPageKey(pageKey);
            respVO.setColumns(null);
        }
        respVO.setUseGlobal(useGlobal);
        respVO.setHasGlobal(global != null && CollUtil.isNotEmpty(JSONUtil.parseArray(global.getColumnsJson())));
        respVO.setHasPersonal(personal != null && CollUtil.isNotEmpty(JSONUtil.parseArray(personal.getColumnsJson())));
        respVO.setGlobalEditable(globalEditable);
        if (!useGlobal && personal != null) {
            respVO.setMode("personal");
        } else if (global != null && CollUtil.isNotEmpty(JSONUtil.parseArray(global.getColumnsJson()))) {
            respVO.setMode("global");
        } else {
            respVO.setMode("default");
        }
        return respVO;
    }

    @Override
    public ColumnConfigRespVO getColumnConfig(Long userId, String pageKey) {
        return getColumnConfig(userId, pageKey, false);
    }

    @Override
    public void setUseGlobal(Long userId, String pageKey, Boolean useGlobal) {
        CrmColumnConfigDO personal = columnConfigMapper.selectByUserIdAndPageKey(userId, pageKey);
        if (personal == null) {
            // 没有个人配置时：采用全局无需处理；想改用个人则需要先保存一次个人配置
            return;
        }
        CrmColumnConfigDO updateObj = new CrmColumnConfigDO();
        updateObj.setId(personal.getId());
        updateObj.setUseGlobal(Boolean.TRUE.equals(useGlobal));
        columnConfigMapper.updateById(updateObj);
    }

    @Override
    public void resetColumnConfig(Long userId, String pageKey) {
        columnConfigMapper.deleteByUserIdAndPageKey(userId, pageKey);
    }

    @Override
    public void resetGlobalColumnConfig(String pageKey) {
        columnConfigMapper.deleteByUserIdAndPageKey(GLOBAL_USER_ID, pageKey);
    }

    private void saveConfig(Long userId, ColumnConfigSaveReqVO reqVO, Boolean useGlobal) {
        String columnsJson = JSONUtil.toJsonStr(reqVO.getColumns());
        CrmColumnConfigDO existing = columnConfigMapper.selectByUserIdAndPageKey(userId, reqVO.getPageKey());
        if (existing == null) {
            CrmColumnConfigDO config = CrmColumnConfigDO.builder()
                    .userId(userId)
                    .pageKey(reqVO.getPageKey())
                    .columnsJson(columnsJson)
                    .useGlobal(useGlobal)
                    .build();
            columnConfigMapper.insert(config);
        } else {
            CrmColumnConfigDO updateObj = new CrmColumnConfigDO();
            updateObj.setId(existing.getId());
            updateObj.setColumnsJson(columnsJson);
            updateObj.setUseGlobal(useGlobal);
            columnConfigMapper.updateById(updateObj);
        }
    }

    private ColumnConfigRespVO buildResp(String pageKey, CrmColumnConfigDO config) {
        if (config == null || CollUtil.isEmpty(JSONUtil.parseArray(config.getColumnsJson()))) {
            return null;
        }
        ColumnConfigRespVO respVO = new ColumnConfigRespVO();
        respVO.setPageKey(pageKey);
        respVO.setColumns(JSONUtil.toList(config.getColumnsJson(), ColumnConfigRespVO.ColumnItemVO.class));
        return respVO;
    }

}
