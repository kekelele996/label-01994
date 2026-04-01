package com.music.interceptor;

import com.music.common.BusinessException;
import com.music.common.Constants;
import com.music.util.JwtUtil;
import com.music.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    private final JwtUtil jwtUtil;
    
    // 允许匿名GET访问的路径前缀
    private static final List<String> ANONYMOUS_GET_PATHS = Arrays.asList(
            "/api/songs",
            "/api/playlists",
            "/api/artists",
            "/api/albums"
    );
    
    // 允许匿名POST访问的路径（正则匹配）
    private static final List<String> ANONYMOUS_POST_PATHS = Arrays.asList(
            "/api/songs/\\d+/play"
    );
    
    // 需要管理员权限的路径前缀
    private static final String ADMIN_PATH_PREFIX = "/api/admin";
    
    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        String path = request.getRequestURI();
        String method = request.getMethod();
        
        // 检查是否是允许匿名GET访问的路径
        if ("GET".equalsIgnoreCase(method)) {
            for (String prefix : ANONYMOUS_GET_PATHS) {
                if (path.startsWith(prefix)) {
                    // 尝试解析token设置用户信息（可选）
                    trySetUserContext(request);
                    return true;
                }
            }
        }
        
        // 检查是否是允许匿名POST访问的路径
        if ("POST".equalsIgnoreCase(method)) {
            for (String pattern : ANONYMOUS_POST_PATHS) {
                if (path.matches(pattern)) {
                    // 尝试解析token设置用户信息（可选）
                    trySetUserContext(request);
                    return true;
                }
            }
        }
        
        // 其他请求需要验证token
        String token = request.getHeader(Constants.TOKEN_HEADER);
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(401, "未登录");
        }
        
        if (token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.substring(Constants.TOKEN_PREFIX.length());
        }
        
        try {
            if (jwtUtil.isTokenExpired(token)) {
                throw new BusinessException(401, "登录已过期");
            }
            
            Long userId = jwtUtil.getUserId(token);
            String username = jwtUtil.getUsername(token);
            Integer role = jwtUtil.getRole(token);
            
            UserContext.setUserId(userId);
            UserContext.setUsername(username);
            UserContext.setRole(role);
            
            // 管理端接口需要管理员角色
            if (path.startsWith(ADMIN_PATH_PREFIX) && role != Constants.ROLE_ADMIN) {
                throw new BusinessException(403, "无权限访问管理接口");
            }
            
            return true;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(401, "无效的Token");
        }
    }
    
    /**
     * 尝试设置用户上下文（用于匿名访问时可选的用户信息）
     */
    private void trySetUserContext(HttpServletRequest request) {
        String token = request.getHeader(Constants.TOKEN_HEADER);
        if (StringUtils.hasText(token)) {
            if (token.startsWith(Constants.TOKEN_PREFIX)) {
                token = token.substring(Constants.TOKEN_PREFIX.length());
            }
            try {
                if (!jwtUtil.isTokenExpired(token)) {
                    UserContext.setUserId(jwtUtil.getUserId(token));
                    UserContext.setUsername(jwtUtil.getUsername(token));
                    UserContext.setRole(jwtUtil.getRole(token));
                }
            } catch (Exception ignored) {
            }
        }
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
