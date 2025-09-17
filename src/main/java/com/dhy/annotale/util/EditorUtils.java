package com.dhy.annotale.util;

import com.dhy.annotale.manager.CodeCacheManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiFile;
import com.intellij.openapi.fileEditor.FileEditorManager;

public class EditorUtils {
    
    /**
     * 获取当前编辑器
     */
    public static Editor getCurrentEditor(Project project) {
        if (project == null) return null;
        
        // 使用FileEditorManager获取当前编辑器
        FileEditorManager fileEditorManager = FileEditorManager.getInstance(project);
        if (fileEditorManager != null) {
            return fileEditorManager.getSelectedTextEditor();
        }
        
        return null;
    }
    
    /**
     * 获取当前虚拟文件
     */
//    public static VirtualFile getCurrentVirtualFile(Project project) {
//        if (project == null) return null;
//
//        // 使用FileEditorManager获取当前文件
//        FileEditorManager fileEditorManager = FileEditorManager.getInstance(project);
//        if (fileEditorManager != null) {
//            return fileEditorManager.getSelectedFiles()[0];
//        }
//
//        return null;
//    }
    public static VirtualFile getCurrentVirtualFile(Project project) {
        if (project == null || project.isDisposed()) return null; // 检查项目是否已被销毁

        // 使用FileEditorManager获取当前文件
        FileEditorManager fileEditorManager = FileEditorManager.getInstance(project);
        VirtualFile[] selectedFiles = fileEditorManager.getSelectedFiles();
        return selectedFiles.length > 0 ? selectedFiles[0] : null;
    }
    
    /**
     * 检查当前编辑器是否有效
     */
    public static boolean isValidEditor(Editor editor) {
        return editor != null && editor.getDocument() != null;
    }
    
    /**
     * 检查当前文件是否是Java文件
     */
    public static boolean isJavaFile(VirtualFile virtualFile) {
        return virtualFile != null && "java".equals(virtualFile.getExtension());
    }
    
    /**
     * 获取当前PSI文件
     */
    public static PsiFile getCurrentPsiFile(Project project) {
        Editor editor = getCurrentEditor(project);
        if (editor != null) {
            return PsiDocumentManager.getInstance(project).getPsiFile(editor.getDocument());
        }
        return null;
    }

    /**
     * 缓存原始代码
     */
    public static void cacheOriginalCode(Project project, VirtualFile virtualFile, String originalCode) {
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

} 