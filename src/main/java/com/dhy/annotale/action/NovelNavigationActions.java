package com.dhy.annotale.action;

import com.dhy.annotale.manager.NovelPaginationManager;
import com.dhy.annotale.NovelToolWindow;
import com.dhy.annotale.manager.NovelToolWindowManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

public class NovelNavigationActions {
    
    /**
     * 上一页动作
     */
    public static class PreviousPageAction extends AnAction {
        
        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            Project project = e.getProject();
            if (project != null) {
                NovelToolWindow novelToolWindow = NovelToolWindowManager.getToolWindow(project);
                if (novelToolWindow != null) {
                    // 执行上一页操作
                    novelToolWindow.goToPreviousPage();
                    
                    // 显示当前页信息（简化版本）
                    NovelPaginationManager paginationManager = novelToolWindow.getPaginationManager();
                    if (paginationManager != null) {
                        int currentPage = novelToolWindow.getCurrentPage();
                        NovelPaginationManager.PageInfo pageInfo = paginationManager.getPageInfo(currentPage);
//                        com.intellij.openapi.ui.Messages.showInfoMessage(
//                            "已切换到第" + currentPage + "页\n" + pageInfo.toString(),
//                            "页面切换"
//                        );
                    }
                } else {
                    com.intellij.openapi.ui.Messages.showWarningDialog(
                        "请先打开小说工具窗口并配置小说文件", 
                        "提示"
                    );
                }
            }
        }
        
        @Override
        public void update(@NotNull AnActionEvent e) {
            Project project = e.getProject();
            if (project != null) {
                // 只要项目存在且Tool Window已注册就启用快捷键
                NovelToolWindow novelToolWindow = NovelToolWindowManager.getToolWindow(project);
                boolean enabled = novelToolWindow != null;
                e.getPresentation().setEnabled(enabled);
            } else {
                e.getPresentation().setEnabled(false);
            }
        }
    }
    
    /**
     * 下一页动作
     */
    public static class NextPageAction extends AnAction {
        
        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            Project project = e.getProject();
            if (project != null) {
                NovelToolWindow novelToolWindow = NovelToolWindowManager.getToolWindow(project);
                if (novelToolWindow != null) {
                    // 执行下一页操作
                    novelToolWindow.goToNextPage();
                    
                    // 显示当前页信息（简化版本）
                    NovelPaginationManager paginationManager = novelToolWindow.getPaginationManager();
                    if (paginationManager != null) {
                        int currentPage = novelToolWindow.getCurrentPage();
                        NovelPaginationManager.PageInfo pageInfo = paginationManager.getPageInfo(currentPage);
//                        com.intellij.openapi.ui.Messages.showInfoMessage(
//                            "已切换到第" + currentPage + "页\n" + pageInfo.toString(),
//                            "页面切换"
//                        );
                    }
                } else {
                    com.intellij.openapi.ui.Messages.showWarningDialog(
                        "请先打开小说工具窗口并配置小说文件", 
                        "提示"
                    );
                }
            }
        }
        
        @Override
        public void update(@NotNull AnActionEvent e) {
            Project project = e.getProject();
            if (project != null) {
                // 只要项目存在且Tool Window已注册就启用快捷键
                NovelToolWindow novelToolWindow = NovelToolWindowManager.getToolWindow(project);
                boolean enabled = novelToolWindow != null;
                e.getPresentation().setEnabled(enabled);
            } else {
                e.getPresentation().setEnabled(false);
            }
        }
    }
    
    /**
     * 跳转页面动作
     */
    public static class JumpPageAction extends AnAction {
        
        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            Project project = e.getProject();
            if (project != null) {
                NovelToolWindow novelToolWindow = NovelToolWindowManager.getToolWindow(project);
                if (novelToolWindow != null) {
                    // 执行跳转操作
                    novelToolWindow.jumpToPage();
                } else {
                    com.intellij.openapi.ui.Messages.showWarningDialog(
                        "请先打开小说工具窗口并配置小说文件", 
                        "提示"
                    );
                }
            }
        }
        
        @Override
        public void update(@NotNull AnActionEvent e) {
            Project project = e.getProject();
            if (project != null) {
                // 只要项目存在且Tool Window已注册就启用快捷键
                NovelToolWindow novelToolWindow = NovelToolWindowManager.getToolWindow(project);
                boolean enabled = novelToolWindow != null;
                e.getPresentation().setEnabled(enabled);
            } else {
                e.getPresentation().setEnabled(false);
            }
        }
    }
} 