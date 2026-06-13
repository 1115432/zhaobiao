package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 中间体原料代码全局序列表（单行 id=1）
 */
@Data
@TableName("emc_intermediate_code_seq")
public class IntermediateCodeSeq {

    @TableId
    private Long id;

    private Long nextSeq;
}
