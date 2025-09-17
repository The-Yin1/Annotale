package com.dhy.annotale.test;

import com.dhy.annotale.NovelToolWindow;
import com.dhy.annotale.manager.NovelPaginationManager;
import com.dhy.annotale.manager.NovelToolWindowManager;
import com.dhy.annotale.util.EditorUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

/**
 * 小说导航功能测试类
 * 用于验证快捷键和按钮功能是否正常工作
 */
public class NovelNavigationTest {
    
    /**
     * 测试导航功能
     */
    public static void testNavigation(Project project) {
        if (project == null) {
            Messages.showErrorDialog("项目为空，无法测试", "测试失败");
            return;
        }
        
        // 测试Tool Window管理器
        NovelToolWindow novelToolWindow = NovelToolWindowManager.getToolWindow(project);
        if (novelToolWindow == null) {
            Messages.showWarningDialog(
                "Tool Window未注册，请先打开小说工具窗口", 
                "测试结果"
            );
            return;
        }
        
        // 测试分页管理器
        NovelPaginationManager paginationManager = novelToolWindow.getPaginationManager();
        if (paginationManager == null) {
            Messages.showWarningDialog(
                "分页管理器为空，请先配置小说文件", 
                "测试结果"
            );
            return;
        }
        
        // 测试当前页信息
        int currentPage = novelToolWindow.getCurrentPage();
        int totalPages = paginationManager.getTotalPages();
        int totalComments = paginationManager.getTotalComments();
        
        String message = String.format(
            "导航功能测试成功！\n" +
            "当前页: %d\n" +
            "总页数: %d\n" +
            "总注释数: %d\n" +
            "每页注释数: %d",
            currentPage, totalPages, totalComments, paginationManager.getCommentsPerPage()
        );
        
        Messages.showInfoMessage(message, "测试成功");
    }
    
    /**
     * 测试编辑器获取功能
     */
    public static void testEditorUtils(Project project) {
        if (project == null) {
            Messages.showErrorDialog("项目为空，无法测试", "测试失败");
            return;
        }
        
        // 测试编辑器获取
        var editor = EditorUtils.getCurrentEditor(project);
        var virtualFile = EditorUtils.getCurrentVirtualFile(project);
        var psiFile = EditorUtils.getCurrentPsiFile(project);
        
        StringBuilder message = new StringBuilder("编辑器工具测试结果:\n");
        message.append("当前编辑器: ").append(editor != null ? "已获取" : "未获取").append("\n");
        message.append("当前文件: ").append(virtualFile != null ? virtualFile.getName() : "未获取").append("\n");
        message.append("PSI文件: ").append(psiFile != null ? "已获取" : "未获取").append("\n");
        
        if (virtualFile != null) {
            message.append("文件类型: ").append(virtualFile.getExtension()).append("\n");
            message.append("是否Java文件: ").append(EditorUtils.isJavaFile(virtualFile) ? "是" : "否");
        }
        
        Messages.showInfoMessage(message.toString(), "编辑器工具测试");
    }
    
    /**
     * 测试快捷键功能
     */
    public static void testShortcuts(Project project) {
        if (project == null) {
            Messages.showErrorDialog("项目为空，无法测试", "测试失败");
            return;
        }
        
        StringBuilder message = new StringBuilder("快捷键测试:\n");
        message.append("Ctrl + Meta + Alt + / : 打开小说配置对话框\n");
        message.append("Ctrl + Meta + Alt + ← : 上一页\n");
        message.append("Ctrl + Meta + Alt + → : 下一页\n");
        message.append("Ctrl + Meta + Alt + J : 跳转页面\n\n");
        message.append("请尝试使用这些快捷键来测试功能是否正常。");
        
        Messages.showInfoMessage(message.toString(), "快捷键测试");
    }
} 