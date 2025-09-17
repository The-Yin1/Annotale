package com.dhy.demo.action;

import com.dhy.demo.manager.CodeCacheManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;

/**
 * 恢复原代码Action
 */
public class RestoreCodeAction extends AnAction {
    
    public RestoreCodeAction() {
        super("恢复原代码", "恢复文件到原始状态", null);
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
        
        // 检查是否有缓存的原始代码
        CodeCacheManager cacheManager = CodeCacheManager.getInstance(project);
        if (!cacheManager.hasOriginalCode(virtualFile.getPath())) {
//            Messages.showInfoMessage("没有找到该文件的原始代码缓存", "提示");
            return;
        }
        
        // 获取原始代码
        String originalCode = cacheManager.getOriginalCode(virtualFile.getPath());
        if (originalCode == null || originalCode.isEmpty()) {
//            Messages.showInfoMessage("原始代码为空", "提示");
            return;
        }
        
        // 恢复代码
        try {
            Document document = editor.getDocument();
            WriteCommandAction.runWriteCommandAction(project, () -> {
                document.setText(originalCode);
            });
            
//            Messages.showInfoMessage("代码已恢复到原始状态", "成功");
            
        } catch (Exception ex) {
//            Messages.showErrorDialog("恢复代码时发生错误: " + ex.getMessage(), "错误");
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
        
        // 如果有缓存管理器，检查是否有原始代码缓存
        if (enabled) {
            try {
                CodeCacheManager cacheManager = CodeCacheManager.getInstance(project);
                enabled = cacheManager.hasOriginalCode(virtualFile.getPath());
            } catch (Exception ex) {
                enabled = false;
            }
        }
        
        e.getPresentation().setEnabled(enabled);
    }
}
