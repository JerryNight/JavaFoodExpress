package com.sky.controller.admin;

import com.sky.constant.MessageConstant;
import com.sky.result.Result;
import com.sky.utils.AliOssUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.UUID;


/**
 * ClassName: CommonController
 * Description:  通用接口
 *
 * @Author lyt
 * @Create 2024/9/14 12:09
 * @Version 1.0
 */
@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
@Slf4j
public class CommonController {

    @Autowired
    AliOssUtil aliOssUtil;

    /**
     * 文件上传接口。二进制文件的接口参数：MultipartFile file（形参名file必须和前端传入的参数名保持一致）
     *
     * @param file 需要上传的文件
     * @return 返回url地址，前端也需要地址，进行页面回显
     */
    @PostMapping("upload")
    @ApiOperation("文件上传")
    public Result<String> upload(MultipartFile file) {
        log.info("文件上传：{}", file);
        try {
            // 截取file文件的扩展名
            String filename = file.getOriginalFilename();
            String extention = filename.substring(filename.lastIndexOf("."));
            // 使用uuid拼接扩展名，防止文件名重复
            String objectName = UUID.randomUUID().toString() + extention;
            // 上传文件
            String filePath = aliOssUtil.upload(file.getBytes(), objectName);
            // 把URL返回给前端
            return Result.success(filePath);
        } catch (IOException e) {
            log.info("文件上传失败: {}",e);
        }

        return Result.error(MessageConstant.UPLOAD_FAILED);
    }
}
