package com.dhy.annotale.action;

import com.dhy.annotale.*;
import com.dhy.annotale.manager.CodeCacheManager;
import com.dhy.annotale.manager.NovelToolWindowManager;
import com.dhy.annotale.manager.NovelSettingsManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;

import java.io.IOException;
import java.util.List;

public class NovelAction extends AnAction {

    @Override
    public void actionPerformed(AnActionEvent e) {
        // 获取当前项目
        Project project = e.getProject();
        if (project == null) {
            Messages.showErrorDialog("无法获取项目信息", "错误");
            return;
        }

        // 获取当前编辑器
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        if (editor == null) {
            Messages.showErrorDialog("请先打开一个文件", "错误");
            return;
        }

        // 获取当前文件
        VirtualFile virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE);
        if (virtualFile == null) {
            Messages.showErrorDialog("无法获取当前文件", "错误");
            return;
        }

        // 显示配置对话框
        NovelConfigDialog dialog = new NovelConfigDialog(project, editor);
        if (!dialog.showAndGet()) {
            return; // 用户取消了操作
        }

        // 获取配置参数
        String novelFilePath = dialog.getNovelFilePath();
        NovelService.CommentType commentType = dialog.getCommentType();
        int distributionRatio = dialog.getDistributionRatio();
        int maxCommentLength = dialog.getMaxCommentLength();

        try {
            // 处理小说注释
            processNovelComments(project, editor, virtualFile, novelFilePath, commentType, distributionRatio, maxCommentLength, dialog.getCurrentPage(), dialog.getCommentsPerPage());
            
            // 保存设置
            saveSettings(project, novelFilePath, commentType, distributionRatio, maxCommentLength);
            
            // 通知Tool Window更新
            notifyToolWindowUpdate(project, novelFilePath, commentType, distributionRatio, maxCommentLength);

            // todo 展示ui
//            Messages.showInfoMessage("小说注释已成功添加到代码中！", "成功");
            
        } catch (Exception ex) {
            Messages.showErrorDialog("处理小说注释时发生错误: " + ex.getMessage(), "错误");
            ex.printStackTrace();
        }
    }

    private void processNovelComments(Project project, Editor editor, VirtualFile virtualFile,
                                    String novelFilePath, NovelService.CommentType commentType,
                                    int distributionRatio, int maxCommentLength, int currentPage, int commentsPerPage) throws IOException {
        
        NovelService novelService = new NovelService();
        
        // 读取小说文件
        String novelContent = novelService.readNovelFile(novelFilePath);
        
        // 解析小说段落
        List<String> paragraphs = novelService.parseNovelText(novelContent);
        
        // 获取当前文档内容
        Document document = editor.getDocument();
        String originalCode = document.getText();
        
        // 缓存原始代码（如果还没有缓存的话）
        cacheOriginalCode(project, virtualFile, originalCode);
        
        // 使用自动分页功能
        String resultCode = novelService.distributeNovelToCodeAutoPagination(
            originalCode, paragraphs, commentType, distributionRatio, maxCommentLength, currentPage
        );
        
        // 应用更改
        WriteCommandAction.runWriteCommandAction(project, () -> {
            document.setText(resultCode);
            
            // 保存文件
            PsiDocumentManager.getInstance(project).commitDocument(document);
            
            // 刷新文件
            virtualFile.refresh(false, false);
        });
    }
    
    /**
     * 缓存原始代码
     */
    private void cacheOriginalCode(Project project, VirtualFile virtualFile, String originalCode) {
        try {
            String filePath = virtualFile.getPath();
            CodeCacheManager cacheManager = CodeCacheManager.getInstance(project);
            
            // 只有当缓存不存在时才缓存
            if (!cacheManager.hasOriginalCode(filePath)) {
                cacheManager.cacheOriginalCode(filePath, originalCode);
            }
        } catch (Exception e) {
            // 忽略缓存错误，不影响主要功能
            e.printStackTrace();
        }
    }
    
    private void saveSettings(Project project, String novelFilePath, NovelService.CommentType commentType, 
                            int distributionRatio, int maxCommentLength) {
        try {
            NovelSettingsManager settingsManager = NovelSettingsManager.getInstance(project);
            settingsManager.setLastNovelPath(novelFilePath);
            settingsManager.setLastCommentType(commentType);
            settingsManager.setLastDistributionRatio(distributionRatio);
            settingsManager.setLastMaxCommentLength(maxCommentLength);
        } catch (Exception ex) {
            // 忽略设置保存错误
            ex.printStackTrace();
        }
    }
    
    private void notifyToolWindowUpdate(Project project, String novelFilePath, NovelService.CommentType commentType, 
                                      int distributionRatio, int maxCommentLength) {
        try {
            NovelToolWindow toolWindow = NovelToolWindowManager.getToolWindow(project);
            if (toolWindow != null) {
                // 重新加载数据
                toolWindow.loadNovelData(novelFilePath);
            }
        } catch (Exception ex) {
            // 忽略Tool Window更新错误
            ex.printStackTrace();
        }
    }
}
