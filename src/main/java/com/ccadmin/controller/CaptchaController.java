package com.ccadmin.controller;

import com.ccadmin.common.exception.BusinessException;
import com.ccadmin.common.exception.ErrorCode;
import com.ccadmin.model.dto.ApiResponseDTO;
import com.ccadmin.service.CaptchaService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 验证码控制器
 *
 * @author ccadmin
 * @version 1.0.0
 */
@RestController
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    /**
     * 获取验证码
     *
     * @param captchaId 验证码ID（可选，为空时生成新验证码）
     * @param response HTTP响应
     * @throws IOException IO异常
     */
    @GetMapping(value = "/api/captcha", produces = MediaType.IMAGE_JPEG_VALUE)
    public void getCaptcha(@RequestParam(required = false) String captchaId, HttpServletResponse response) throws IOException {
        CaptchaService.CaptchaInfo captchaInfo;

        // 如果提供了captchaId，则获取对应的验证码；否则生成新验证码
        if (captchaId != null && !captchaId.isEmpty()) {
            captchaInfo = captchaService.getCaptchaById(captchaId);
            if (captchaInfo == null) {
                captchaInfo = captchaService.generateCaptcha();
            }
        } else {
            captchaInfo = captchaService.generateCaptcha();
        }

        // 设置响应头
        response.setContentType("image/jpeg");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        // 将验证码ID存入响应头（前端需要保存）
        response.setHeader("X-Captcha-Id", captchaInfo.getId());

        // 输出图片
        try (OutputStream out = response.getOutputStream()) {
            ImageIO.write(captchaInfo.getImage(), "jpeg", out);
            out.flush();
        }
    }

    /**
     * 获取验证码ID（用于前端）
     *
     * @return 验证码ID
     */
    @GetMapping("/api/captcha/id")
    public ApiResponseDTO<Map<String, String>> getCaptchaId() {
        CaptchaService.CaptchaInfo captchaInfo = captchaService.generateCaptcha();

        Map<String, String> result = new HashMap<>();
        result.put("captchaId", captchaInfo.getId());

        return ApiResponseDTO.success(result);
    }

    /**
     * 验证验证码
     *
     * @param captchaId 验证码ID
     * @param code 验证码
     * @return 验证结果
     */
    @GetMapping("/api/captcha/verify")
    public ApiResponseDTO<Map<String, Object>> verifyCaptcha(@RequestParam String captchaId, @RequestParam String code) {
        boolean result = captchaService.verify(captchaId, code);

        Map<String, Object> data = new HashMap<>();
        data.put("success", result);

        if (!result) {
            return ApiResponseDTO.error(ErrorCode.CAPTCHA_INVALID);
        }

        return ApiResponseDTO.success(data);
    }
}