package com.ruoyi.web.controller.bussiness;

import com.ruoyi.bussiness.domain.TCustomerDuplicate;
import com.ruoyi.bussiness.service.ITCustomerDuplicateService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bussiness/customerDuplicate")
public class TCustomerDuplicateController extends BaseController {

    @Resource
    private ITCustomerDuplicateService customerDuplicateService;

    @PreAuthorize("@ss.hasPermi('bussiness:customerDuplicate:query')")
    @GetMapping("/count")
    public AjaxResult count() {
        return success(customerDuplicateService.countRecords());
    }

    @ApiOperation("查询客户是否重复")
    @PreAuthorize("@ss.hasPermi('bussiness:customerDuplicate:query')")
    @GetMapping("/check")
    public AjaxResult check(String type, String value) {
        try {
            return success(customerDuplicateService.check(type, value));
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        }
    }

    @ApiOperation("导入客户查重资料")
    @PreAuthorize("@ss.hasPermi('bussiness:customerDuplicate:import')")
    @Log(title = "客户查重资料", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            return error("请选择要导入的Excel文件");
        }
        String name = file.getOriginalFilename();
        if (name == null || !(name.toLowerCase().endsWith(".xlsx") || name.toLowerCase().endsWith(".xls"))) {
            return error("只支持xls或xlsx格式文件");
        }
        ExcelUtil<TCustomerDuplicate> util = new ExcelUtil<>(TCustomerDuplicate.class);
        List<TCustomerDuplicate> records = util.importExcel(file.getInputStream());
        Map<String, Object> result = customerDuplicateService.importRecords(records, getUsername());
        return success(result);
    }

    @PreAuthorize("@ss.hasPermi('bussiness:customerDuplicate:import')")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<TCustomerDuplicate> util = new ExcelUtil<>(TCustomerDuplicate.class);
        util.importTemplateExcel(response, "客户查重资料");
    }

    @PreAuthorize("@ss.hasPermi('bussiness:customerDuplicate:export')")
    @Log(title = "客户查重资料", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response) {
        ExcelUtil<TCustomerDuplicate> util = new ExcelUtil<>(TCustomerDuplicate.class);
        util.exportExcel(response, customerDuplicateService.selectAllForExport(), "客户查重资料");
    }
}
