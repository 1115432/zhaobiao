package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_hazardous_substance")
public class HazardousSubstance extends BaseEntity {

    private Long customerId;

    private String fileUuid;

    private String fileName;

    private Long fileSize;

    private String description;

    private String updaterName;
}
