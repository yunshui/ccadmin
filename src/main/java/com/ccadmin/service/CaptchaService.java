package com.ccadmin.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 验证码服务
 *
 * 生成4位数字验证码，支持图形绘制
 * 验证码有效期5分钟
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Service
public class CaptchaService {

    @Value("${app.captcha.length:4}")
    private int length;

    @Value("${app.captcha.expire-seconds:300}")
    private int expireSeconds;

    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final Random RANDOM = new Random();

    // 验证码存储（生产环境应使用Redis）
    private final Map<String, CaptchaInfo> captchaStore = new HashMap<>();

    /**
     * 生成验证码
     *
     * @return 验证码信息
     */
    public CaptchaInfo generateCaptcha() {
        // 生成验证码ID
        String captchaId = generateId();

        // 生成验证码文本
        String code = generateCode();

        // 创建验证码图片
        BufferedImage image = createImage(code);

        // 存储验证码信息
        CaptchaInfo info = new CaptchaInfo();
        info.setId(captchaId);
        info.setCode(code);
        info.setImage(image);
        info.setExpireTime(System.currentTimeMillis() + expireSeconds * 1000L);

        captchaStore.put(captchaId, info);

        return info;
    }

    /**
     * 验证验证码
     *
     * @param captchaId 验证码ID
     * @param code 验证码
     * @return true=验证成功, false=验证失败
     */
    public boolean verify(String captchaId, String code) {
        if (captchaId == null || code == null) {
            return false;
        }

        CaptchaInfo info = captchaStore.get(captchaId);
        if (info == null) {
            return false;
        }

        // 检查是否过期
        if (System.currentTimeMillis() > info.getExpireTime()) {
            captchaStore.remove(captchaId);
            return false;
        }

        // 验证码不区分大小写
        boolean result = info.getCode().equalsIgnoreCase(code);

        // 验证成功后删除验证码
        if (result) {
            captchaStore.remove(captchaId);
        }

        return result;
    }

    /**
     * 通过ID获取验证码
     *
     * @param captchaId 验证码ID
     * @return 验证码信息，如果不存在或已过期则返回null
     */
    public CaptchaInfo getCaptchaById(String captchaId) {
        if (captchaId == null) {
            return null;
        }

        CaptchaInfo info = captchaStore.get(captchaId);
        if (info == null) {
            return null;
        }

        // 检查是否过期
        if (System.currentTimeMillis() > info.getExpireTime()) {
            captchaStore.remove(captchaId);
            return null;
        }

        return info;
    }

    /**
     * 生成验证码ID
     *
     * @return 验证码ID
     */
    private String generateId() {
        return System.currentTimeMillis() + "_" + RANDOM.nextInt(100000);
    }

    /**
     * 生成验证码文本
     *
     * @return 验证码文本
     */
    private String generateCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * 创建验证码图片
     *
     * @param code 验证码文本
     * @return 验证码图片
     */
    private BufferedImage createImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // 设置抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 填充背景色
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        // 绘制干扰线
        for (int i = 0; i < 5; i++) {
            g2d.setColor(getRandomColor());
            g2d.drawLine(
                    RANDOM.nextInt(WIDTH),
                    RANDOM.nextInt(HEIGHT),
                    RANDOM.nextInt(WIDTH),
                    RANDOM.nextInt(HEIGHT)
            );
        }

        // 绘制验证码
        g2d.setFont(new Font("Arial", Font.BOLD, 28));
        for (int i = 0; i < code.length(); i++) {
            g2d.setColor(getRandomColor());
            g2d.drawString(
                    String.valueOf(code.charAt(i)),
                    20 + i * 25,
                    28 + RANDOM.nextInt(8) - 4
            );
        }

        // 绘制干扰点
        for (int i = 0; i < 30; i++) {
            g2d.setColor(getRandomColor());
            g2d.fillOval(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT), 2, 2);
        }

        g2d.dispose();
        return image;
    }

    /**
     * 获取随机颜色
     *
     * @return 随机颜色
     */
    private Color getRandomColor() {
        return new Color(
                RANDOM.nextInt(150),
                RANDOM.nextInt(150),
                RANDOM.nextInt(150)
        );
    }

    /**
     * 验证码信息类
     */
    public static class CaptchaInfo {
        private String id;
        private String code;
        private BufferedImage image;
        private long expireTime;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public BufferedImage getImage() {
            return image;
        }

        public void setImage(BufferedImage image) {
            this.image = image;
        }

        public long getExpireTime() {
            return expireTime;
        }

        public void setExpireTime(long expireTime) {
            this.expireTime = expireTime;
        }
    }
}