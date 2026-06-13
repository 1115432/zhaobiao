package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_hazardous_substance_history")
public class HazardousSubstanceHistory extends BaseEntity {

    private Long customerId;

    private Long substanceId;

    private String fileUuid;

    private String fileName;

    private Long fileSize;

    private String description;

    private String updaterName;
}
