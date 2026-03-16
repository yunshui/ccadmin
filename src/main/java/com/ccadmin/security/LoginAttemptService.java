package com.ccadmin.security;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 登录尝试限制服务
 *
 * 记录登录失败次数，超过限制后锁定账户
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Service
public class LoginAttemptService {

    private final Map<String, LoginAttemptInfo> attemptMap = new HashMap<>();
    private final Map<String, Long> lockMap = new HashMap<>();

    private int maxAttempts = 5;
    private long lockDuration = TimeUnit.MINUTES.toMillis(30);

    /**
     * 记录登录失败尝试
     *
     * @param username 用户名
     */
    public void recordFailedAttempt(String username) {
        if (username == null) {
            return;
        }

        LoginAttemptInfo info = attemptMap.get(username);
        if (info == null) {
            info = new LoginAttemptInfo();
            attemptMap.put(username, info);
        }

        info.increment();
        info.updateLastAttemptTime();

        // 如果达到最大尝试次数，锁定账户
        if (info.getAttempts() >= maxAttempts) {
            lockAccount(username);
        }
    }

    /**
     * 重置登录尝试次数
     *
     * @param username 用户名
     */
    public void resetAttempts(String username) {
        if (username != null) {
            attemptMap.remove(username);
            lockMap.remove(username);
        }
    }

    /**
     * 检查账户是否被锁定
     *
     * @param username 用户名
     * @return true=已锁定, false=未锁定
     */
    public boolean isLocked(String username) {
        if (username == null) {
            return false;
        }

        Long lockTime = lockMap.get(username);
        if (lockTime == null) {
            return false;
        }

        // 检查锁定是否已过期
        if (System.currentTimeMillis() > lockTime + lockDuration) {
            lockMap.remove(username);
            attemptMap.remove(username);
            return false;
        }

        return true;
    }

    /**
     * 获取剩余锁定时间（秒）
     *
     * @param username 用户名
     * @return 剩余锁定时间（秒），0表示未锁定
     */
    public long getRemainingLockTime(String username) {
        if (username == null) {
            return 0;
        }

        Long lockTime = lockMap.get(username);
        if (lockTime == null) {
            return 0;
        }

        long remaining = lockTime + lockDuration - System.currentTimeMillis();
        return remaining > 0 ? TimeUnit.MILLISECONDS.toSeconds(remaining) : 0;
    }

    /**
     * 获取登录失败次数
     *
     * @param username 用户名
     * @return 失败次数
     */
    public int getAttempts(String username) {
        if (username == null) {
            return 0;
        }

        LoginAttemptInfo info = attemptMap.get(username);
        return info != null ? info.getAttempts() : 0;
    }

    /**
     * 锁定账户
     *
     * @param username 用户名
     */
    private void lockAccount(String username) {
        lockMap.put(username, System.currentTimeMillis());
    }

    /**
     * 设置最大尝试次数
     *
     * @param maxAttempts 最大尝试次数
     */
    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    /**
     * 设置锁定时长（毫秒）
     *
     * @param lockDuration 锁定时长（毫秒）
     */
    public void setLockDuration(long lockDuration) {
        this.lockDuration = lockDuration;
    }

    /**
     * 登录尝试信息
     */
    private static class LoginAttemptInfo {
        private int attempts;
        private long lastAttemptTime;

        public void increment() {
            attempts++;
        }

        public int getAttempts() {
            return attempts;
        }

        public void updateLastAttemptTime() {
            this.lastAttemptTime = System.currentTimeMillis();
        }

        public long getLastAttemptTime() {
            return lastAttemptTime;
        }
    }
}