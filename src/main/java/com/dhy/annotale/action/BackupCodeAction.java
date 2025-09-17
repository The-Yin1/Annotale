package com.dhy.annotale.action;

import com.dhy.annotale.manager.CodeCacheManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

/**
 * 备份原代码Action
 */
public class BackupCodeAction extends AnAction {
    
    public BackupCodeAction() {
        super("备份原代码", "备份当前文件的原始代码", null);
    }
    
    @Override
    public void actionPerformed(AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) {
//            Messages.showErrorDialog("无法获取项目", "错误");
            return;
        }
        
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        if (editor == null) {
//            Messages.showErrorDialog("请先打开一个文件", "错误");
            return;
        }
        
        VirtualFile virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE);
        if (virtualFile == null) {
//            Messages.showErrorDialog("无法获取当前文件", "错误");
            return;
        }
        
        // 获取当前文件内容
        String currentCode = editor.getDocument().getText();
        if (currentCode == null || currentCode.trim().isEmpty()) {
//            Messages.showInfoMessage("文件内容为空，无法备份", "提示");
            return;
        }
        
        // 备份代码到缓存
        try {
            CodeCacheManager cacheManager = CodeCacheManager.getInstance(project);
            String filePath = virtualFile.getPath();
            
            // 检查是否已经有备份
            if (cacheManager.hasOriginalCode(filePath)) {
                // 更新现有备份
                cacheManager.cacheOriginalCode(filePath, currentCode);
//                Messages.showInfoMessage("已更新文件的原代码备份", "备份成功");
            } else {
                // 创建新备份
                cacheManager.cacheOriginalCode(filePath, currentCode);
//                Messages.showInfoMessage("已成功备份文件的原代码", "备份成功");
            }
            
        } catch (Exception ex) {
//            Messages.showErrorDialog("备份代码时发生错误: " + ex.getMessage(), "错误");
            ex.printStackTrace();
        }
    }
    
    @Override
    public void update(AnActionEvent e) {
        Project project = e.getProject();
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        VirtualFile virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE);
        
        // 只有在有项目、编辑器和文件时才启用
        boolean enabled = project != null && editor != null && virtualFile != null;
        
        // 检查文件是否有内容
        if (enabled) {
            try {
                String currentCode = editor.getDocument().getText();
                enabled = currentCode != null && !currentCode.trim().isEmpty();
            } catch (Exception ex) {
                enabled = false;
            }
        }
        
        e.getPresentation().setEnabled(enabled);
    }
}
