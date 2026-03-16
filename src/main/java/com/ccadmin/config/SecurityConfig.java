package com.ccadmin.config;

import com.ccadmin.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * Spring Security配置
 *
 * @author ccadmin
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    /**
     * 密码编码器（实际使用AES，这里仅用于兼容Spring Security）
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    /**
     * HttpSession事件发布器
     */
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    /**
     * 配置认证
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder());
    }

    /**
     * 配置HTTP安全
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF（前后端分离）
            .csrf().disable()

            // 配置会话管理
            .sessionManagement()
                .maximumSessions(1)
                .and()
            .and()

            // 配置权限
            .authorizeRequests()
                // 允许匿名访问的路径
                .antMatchers(
                    "/static/**",
                    "/pages/**",
                    "/css/**",
                    "/js/**",
                    "/api/captcha/**",
                    "/api/auth/register",
                    "/api/auth/login",
                    "/error"
                ).permitAll()

                // 其他路径需要认证
                .anyRequest().authenticated()

            .and()

            // 配置登录
            .formLogin()
                .loginPage("/pages/login.html")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/pages/index.html", true)
                .failureUrl("/pages/login.html?error=true")
                .permitAll()

            .and()

            // 配置登出
            .logout()
                .logoutUrl("/api/auth/logout")
                .logoutSuccessUrl("/pages/login.html?logout=true")
                .permitAll()

            .and()

            // 异常处理
            .exceptionHandling()
                .authenticationEntryPoint((request, response, authException) -> {
                    // 如果是API请求，返回JSON
                    if (request.getRequestURI().startsWith("/api/")) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.setStatus(401);
                        response.getWriter().write("{\"code\":401,\"message\":\"未授权\"}");
                    } else {
                        // 否则重定向到登录页
                        response.sendRedirect("/static/pages/login.html");
                    }
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    // 如果是API请求，返回JSON
                    if (request.getRequestURI().startsWith("/api/")) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.setStatus(403);
                        response.getWriter().write("{\"code\":403,\"message\":\"禁止访问\"}");
                    } else {
                        // 否则返回403页面
                        response.sendError(403, accessDeniedException.getMessage());
                    }
                });
    }
}