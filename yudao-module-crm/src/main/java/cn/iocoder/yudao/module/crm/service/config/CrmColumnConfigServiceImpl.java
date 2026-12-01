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

    @Resource
    private CrmColumnConfigMapper columnConfigMapper;

    @Override
    public void saveColumnConfig(Long userId, ColumnConfigSaveReqVO reqVO) {
        String columnsJson = JSONUtil.toJsonStr(reqVO.getColumns());
        CrmColumnConfigDO existing = columnConfigMapper.selectByUserIdAndPageKey(userId, reqVO.getPageKey());
        if (existing == null) {
            // 不存在，插入
            CrmColumnConfigDO config = CrmColumnConfigDO.builder()
                    .userId(userId)
                    .pageKey(reqVO.getPageKey())
                    .columnsJson(columnsJson)
                    .build();
            columnConfigMapper.insert(config);
        } else {
            // 存在，更新
            CrmColumnConfigDO updateObj = new CrmColumnConfigDO();
            updateObj.setId(existing.getId());
            updateObj.setColumnsJson(columnsJson);
            columnConfigMapper.updateById(updateObj);
        }
    }

    @Override
    public ColumnConfigRespVO getColumnConfig(Long userId, String pageKey) {
        CrmColumnConfigDO config = columnConfigMapper.selectByUserIdAndPageKey(userId, pageKey);
        if (config == null || CollUtil.isEmpty(JSONUtil.parseArray(config.getColumnsJson()))) {
            return null;
        }
        ColumnConfigRespVO respVO = new ColumnConfigRespVO();
        respVO.setPageKey(config.getPageKey());
        respVO.setColumns(JSONUtil.toList(config.getColumnsJson(), ColumnConfigRespVO.ColumnItemVO.class));
        return respVO;
    }

    @Override
    public void resetColumnConfig(Long userId, String pageKey) {
        columnConfigMapper.deleteByUserIdAndPageKey(userId, pageKey);
    }

}
