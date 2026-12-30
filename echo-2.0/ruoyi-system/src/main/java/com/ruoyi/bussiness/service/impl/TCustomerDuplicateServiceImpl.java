package com.ruoyi.bussiness.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.bussiness.domain.TCustomerDuplicate;
import com.ruoyi.bussiness.mapper.TCustomerDuplicateMapper;
import com.ruoyi.bussiness.service.ITCustomerDuplicateService;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class TCustomerDuplicateServiceImpl extends ServiceImpl<TCustomerDuplicateMapper, TCustomerDuplicate>
        implements ITCustomerDuplicateService {

    @Resource
    private TCustomerDuplicateMapper customerDuplicateMapper;

    @Override
    public Long countRecords() {
        return customerDuplicateMapper.countRecords();
    }

    @Override
    public Map<String, Object> check(String type, String value) {
        String normalized = normalize(type, value);
        if (StringUtils.isBlank(normalized)) {
            throw new IllegalArgumentException("请输入要查询的内容");
        }
        if (!"phone".equals(type) && !"address".equals(type)) {
            throw new IllegalArgumentException("不支持的查询类型");
        }
        TCustomerDuplicate record = customerDuplicateMapper.selectByNormalized(type, normalized);
        Map<String, Object> result = new HashMap<>();
        result.put("duplicate", record != null);
        result.put("type", type);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importRecords(List<TCustomerDuplicate> records, String operator) {
        int total = records == null ? 0 : records.size();
        int imported = 0;
        int duplicated = 0;
        int invalid = 0;
        Set<String> phones = new HashSet<>();
        Set<String> addresses = new HashSet<>();
        if (records != null) {
            for (TCustomerDuplicate record : records) {
                if (record == null) {
                    invalid++;
                    continue;
                }
                String phone = normalize("phone", record.getPhone());
                String address = normalize("address", record.getAddress());
                if (StringUtils.isBlank(phone) && StringUtils.isBlank(address)) {
                    invalid++;
                    continue;
                }
                if (StringUtils.isNotBlank(phone)) {
                    record.setPhoneNormalized(phone);
                }
                if (StringUtils.isNotBlank(address)) {
                    record.setAddressNormalized(address);
                }
                if (StringUtils.isBlank(record.getPhone())) {
                    record.setPhone(null);
                }
                if (StringUtils.isBlank(record.getAddress())) {
                    record.setAddress(null);
                }
                record.setCreateBy(operator);
                if ((StringUtils.isNotBlank(phone) && !phones.add(phone))
                        || (StringUtils.isNotBlank(address) && !addresses.add(address))) {
                    duplicated++;
                    continue;
                }
                int affected = customerDuplicateMapper.insertIgnore(record);
                if (affected > 0) {
                    imported++;
                } else {
                    duplicated++;
                }
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("imported", imported);
        result.put("duplicated", duplicated);
        result.put("invalid", invalid);
        return result;
    }

    @Override
    public List<TCustomerDuplicate> selectAllForExport() {
        return customerDuplicateMapper.selectAllForExport();
    }

    private String normalize(String type, String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        String normalized = value.trim();
        if ("phone".equals(type)) {
            normalized = normalized.replaceAll("[^0-9+]", "");
            if (normalized.indexOf('+') > 0) {
                normalized = normalized.replace("+", "");
            }
        } else if ("address".equals(type)) {
            normalized = normalized.toLowerCase();
        }
        return normalized;
    }
}
