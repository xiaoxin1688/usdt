package com.ruoyi.bussiness.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.bussiness.domain.TCustomerDuplicate;

import java.util.List;
import java.util.Map;

public interface ITCustomerDuplicateService extends IService<TCustomerDuplicate> {
    Long countRecords();

    Map<String, Object> check(String type, String value);

    Map<String, Object> importRecords(List<TCustomerDuplicate> records, String operator);

    List<TCustomerDuplicate> selectAllForExport();
}
