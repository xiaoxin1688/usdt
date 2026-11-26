package com.ruoyi.bussiness.service.impl;

import com.ruoyi.bussiness.service.FileService;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class FileServiceImpl implements FileService {

    @Override
    public String uploadFileOSS(MultipartFile file, String name) throws IOException {
        String filePath = RuoYiConfig.getUploadPath();
        String fileName = FileUploadUtils.upload(filePath, file);
        String url = Constants.RESOURCE_PREFIX + "/" + StringUtils.substringAfter(fileName, "/");
        return url;
    }
}
