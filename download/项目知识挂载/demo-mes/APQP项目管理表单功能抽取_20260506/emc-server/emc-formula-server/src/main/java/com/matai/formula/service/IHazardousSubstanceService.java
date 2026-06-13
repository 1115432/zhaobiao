package com.matai.formula.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.matai.formula.pojo.bo.HazardousSubstanceQuery;
import com.matai.formula.pojo.dto.HazardousSubstanceUpdateDto;
import com.matai.formula.pojo.dto.HazardousSubstanceUploadDto;
import com.matai.formula.pojo.entity.HazardousSubstance;
import com.matai.formula.pojo.vo.HazardousSubstanceHistoryVo;
import com.matai.formula.pojo.vo.HazardousSubstanceVo;

import java.util.List;

public interface IHazardousSubstanceService extends IService<HazardousSubstance> {

    List<HazardousSubstanceVo> page(HazardousSubstanceQuery query);

    void upload(HazardousSubstanceUploadDto dto);

    void update(Long id, HazardousSubstanceUpdateDto dto);

    void delete(Long id);

    int batchDelete(List<Long> customerIds);

    List<HazardousSubstanceHistoryVo> getHistory(Long substanceId);
}
