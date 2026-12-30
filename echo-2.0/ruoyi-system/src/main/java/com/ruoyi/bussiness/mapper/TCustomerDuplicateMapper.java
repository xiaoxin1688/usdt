package com.ruoyi.bussiness.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.bussiness.domain.TCustomerDuplicate;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TCustomerDuplicateMapper extends BaseMapper<TCustomerDuplicate> {
    Long countRecords();

    TCustomerDuplicate selectByNormalized(@Param("field") String field,
                                          @Param("value") String value);

    int insertIgnore(TCustomerDuplicate record);

    List<TCustomerDuplicate> selectAllForExport();
}
