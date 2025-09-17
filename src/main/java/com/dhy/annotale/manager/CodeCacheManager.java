package com.dhy.annotale.manager;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * 代码缓存管理器
 * 用于存储和恢复原始代码，支持持久化存储
 */
@State(
    name = "CodeCache",
    storages = @Storage("code-cache.xml")
)
public class CodeCacheManager implements PersistentStateComponent<CodeCacheManager.CacheState> {
    
    private CacheState myState = new CacheState();
    
    public static CodeCacheManager getInstance(Project project) {
        return project.getService(CodeCacheManager.class);
    }
    
    @Nullable
    @Override
    public CacheState getState() {
        return myState;
    }
    
    @Override
    public void loadState(@NotNull CacheState state) {
        myState = state;
    }
    
    /**
     * 缓存原始代码
     * @param filePath 文件路径
     * @param originalCode 原始代码内容
     */
    public void cacheOriginalCode(String filePath, String originalCode) {
        if (filePath != null && originalCode != null) {
            myState.originalCodeCache.put(filePath, originalCode);
        }
    }
    
    /**
     * 获取缓存的原始代码
     * @param filePath 文件路径
     * @return 原始代码内容，如果不存在则返回null
     */
    public String getOriginalCode(String filePath) {
        if (filePath != null) {
            return myState.originalCodeCache.get(filePath);
        }
        return null;
    }
    
    /**
     * 检查是否有缓存的原始代码
     * @param filePath 文件路径
     * @return 是否存在缓存
     */
    public boolean hasOriginalCode(String filePath) {
        if (filePath != null) {
            return myState.originalCodeCache.containsKey(filePath);
        }
        return false;
    }
    
    /**
     * 移除缓存的原始代码
     * @param filePath 文件路径
     */
    public void removeOriginalCode(String filePath) {
        if (filePath != null) {
            myState.originalCodeCache.remove(filePath);
        }
    }
    
    /**
     * 清空所有缓存
     */
    public void clearAllCache() {
        myState.originalCodeCache.clear();
    }
    
    /**
     * 获取缓存大小
     * @return 缓存的文件数量
     */
    public int getCacheSize() {
        return myState.originalCodeCache.size();
    }
    
    /**
     * 获取所有缓存的文件路径
     * @return 文件路径集合
     */
    public java.util.Set<String> getCachedFilePaths() {
        return myState.originalCodeCache.keySet();
    }
    
    /**
     * 检查缓存是否为空
     * @return 是否为空
     */
    public boolean isEmpty() {
        return myState.originalCodeCache.isEmpty();
    }
    
    /**
     * 缓存状态类
     */
    public static class CacheState {
        // 使用ConcurrentHashMap确保线程安全
        public Map<String, String> originalCodeCache = new ConcurrentHashMap<>();
    }
}
