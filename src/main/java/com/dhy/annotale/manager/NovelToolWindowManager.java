package com.dhy.annotale.manager;

import com.dhy.annotale.NovelToolWindow;
import com.intellij.openapi.project.Project;
import java.util.concurrent.ConcurrentHashMap;

public class NovelToolWindowManager {
    
    private static final ConcurrentHashMap<Project, NovelToolWindow> toolWindows = new ConcurrentHashMap<>();
    
    /**
     * 注册Tool Window实例
     */
    public static void registerToolWindow(Project project, NovelToolWindow toolWindow) {
        toolWindows.put(project, toolWindow);
    }
    
    /**
     * 获取Tool Window实例
     */
    public static NovelToolWindow getToolWindow(Project project) {
        return toolWindows.get(project);
    }
    
    /**
     * 移除Tool Window实例
     */
    public static void unregisterToolWindow(Project project) {
        toolWindows.remove(project);
    }
    
    /**
     * 检查Tool Window是否存在
     */
    public static boolean hasToolWindow(Project project) {
        return toolWindows.containsKey(project);
    }
} 