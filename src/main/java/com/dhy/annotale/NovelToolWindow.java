package com.dhy.annotale;


import com.dhy.annotale.manager.CodeCacheManager;
import com.dhy.annotale.manager.NovelPaginationManager;
import com.dhy.annotale.manager.NovelSettingsManager;
import com.dhy.annotale.test.ClassBasedCommentsTest;
import com.dhy.annotale.test.NovelNavigationTest;
import com.dhy.annotale.util.CommentUtils;
import com.dhy.annotale.util.EditorUtils;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

public class NovelToolWindow {
    
    private JPanel mainPanel;
    private JLabel currentPageLabel;
    private JLabel totalPagesLabel;
    private JLabel totalCommentsLabel;
    private JLabel codeAnalysisLabel;
    private JButton novelButton;
    private JButton prevPageButton;
    private JButton nextPageButton;
    private JButton jumpPageButton;
    private JSpinner jumpPageSpinner;
    private JButton applyButton;
    private JButton refreshButton;
    private JButton restoreButton;
    private JButton backupButton;
    private JButton testButton;
    
    private Project project;
    private NovelPaginationManager paginationManager;
    private int currentPage = 1;
    // 小说路径
    private String novelFilePath;
    // 注释类型
    private NovelService.CommentType commentType;
    // 注释比例
    private int distributionRatio;
    // 每行最大的注释长度
    private int maxCommentLength;
    
    public NovelToolWindow(Project project) {
        this.project = project;
        createUI();
        
        // 尝试加载上次的配置
        initializeWithLastSettings();
    }
    
    private void initializeWithLastSettings() {
        try {
            String lastNovelPath = getLastNovelPath();
            if (lastNovelPath != null && !lastNovelPath.isEmpty()) {
                // 延迟加载，避免在UI创建时阻塞
                SwingUtilities.invokeLater(() -> {
                    try {
                        loadNovelData(lastNovelPath);
                    } catch (Exception ex) {
                        // 忽略初始化错误
                        ex.printStackTrace();
                    }
                });
            }
        } catch (Exception ex) {
            // 忽略初始化错误
            ex.printStackTrace();
        }
    }
    
    private void createUI() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        
        // 创建小说按钮面板
        JPanel novelButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        novelButton = new JButton("配置");
        novelButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/META-INF/pluginIcon.svg")));
        novelButton.setPreferredSize(new Dimension(120, 40));
        novelButtonPanel.add(novelButton);
        
        // 创建信息面板
        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        currentPageLabel = new JLabel("当前页: 1");
        totalPagesLabel = new JLabel("总页数: 0");
        totalCommentsLabel = new JLabel("总注释数: 0");
        codeAnalysisLabel = new JLabel("代码分析: 等待分析...");
        
        infoPanel.add(currentPageLabel);
        infoPanel.add(totalPagesLabel);
        infoPanel.add(totalCommentsLabel);
        infoPanel.add(codeAnalysisLabel);
        
        // 创建导航面板
        JPanel navigationPanel = new JPanel(new FlowLayout());
        prevPageButton = new JButton("上一页");
        nextPageButton = new JButton("下一页");
        jumpPageButton = new JButton("跳转");
        jumpPageSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        
        navigationPanel.add(prevPageButton);
        navigationPanel.add(nextPageButton);
        navigationPanel.add(new JLabel("跳转到:"));
        navigationPanel.add(jumpPageSpinner);
        navigationPanel.add(jumpPageButton);
        
        // 创建操作面板
        JPanel actionPanel = new JPanel(new FlowLayout());
        applyButton = new JButton("应用当前页");
        refreshButton = new JButton("刷新");
        backupButton = new JButton("备份原代码");
        restoreButton = new JButton("恢复原代码");
        testButton = new JButton("测试功能");
        
        actionPanel.add(applyButton);
        actionPanel.add(refreshButton);
        actionPanel.add(backupButton);
        actionPanel.add(restoreButton);
        actionPanel.add(testButton);
        
        // 添加事件监听器
        setupEventListeners();
        
        // 组装面板
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(novelButtonPanel, BorderLayout.NORTH);
        
        // 创建中间内容面板，包含信息和导航
        JPanel middlePanel = new JPanel(new BorderLayout());
        middlePanel.add(infoPanel, BorderLayout.NORTH);
        middlePanel.add(navigationPanel, BorderLayout.CENTER);
        
        centerPanel.add(middlePanel, BorderLayout.CENTER);
        centerPanel.add(actionPanel, BorderLayout.SOUTH);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // 设置初始状态
        updateButtonStates();
    }
    
    private void setupEventListeners() {
        // 小说按钮
        novelButton.addActionListener(e -> openNovelConfig());
        
        // 上一页按钮
        prevPageButton.addActionListener(e -> goToPreviousPage());
        
        // 下一页按钮
        nextPageButton.addActionListener(e -> goToNextPage());
        
        // 跳转按钮
        jumpPageButton.addActionListener(e -> jumpToPage());
        
        // 应用按钮
        applyButton.addActionListener(e -> applyCurrentPage());
        
                // 刷新按钮
        refreshButton.addActionListener(e -> refreshData());
        
        // 备份按钮
        backupButton.addActionListener(e -> backupOriginalCode());
        
        // 恢复按钮
        restoreButton.addActionListener(e -> restoreOriginalCode());
 
        // 测试按钮
        testButton.addActionListener(e -> testFunctionality());
    }
    
    public void goToPreviousPage() {
        if (currentPage > 1) {
            currentPage--;
            updateUI();
            // 自动应用当前页注释
            applyCurrentPageSilently();
        }
    }
    
    public void goToNextPage() {
        if (paginationManager != null && currentPage < paginationManager.getTotalPages()) {
            currentPage++;
            updateUI();
            // 自动应用当前页注释
            applyCurrentPageSilently();
        }
    }
    
    public void jumpToPage() {
        int targetPage = (Integer) jumpPageSpinner.getValue();
        if (paginationManager != null && paginationManager.isValidPage(targetPage)) {
            currentPage = targetPage;
            updateUI();
            // 自动应用当前页注释
            applyCurrentPageSilently();
        }
    }
    
    /**
     * 打开小说配置对话框
     */
    private void openNovelConfig() {
        try {
            // 获取当前编辑器
            Editor editor = getCurrentEditor();
            if (editor == null) {
//                Messages.showErrorDialog("请先打开一个文件", "错误");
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
            
            // 更新工具窗口的数据
            this.novelFilePath = novelFilePath;
            this.commentType = commentType;
            this.distributionRatio = distributionRatio;
            this.maxCommentLength = maxCommentLength;
            
            // 重新加载小说数据
            loadNovelData(novelFilePath);
            
            // 保存设置
            saveSettings(novelFilePath, commentType, distributionRatio, maxCommentLength);
            
        } catch (Exception ex) {
//            Messages.showErrorDialog("打开配置对话框时发生错误: " + ex.getMessage(), "错误");
            ex.printStackTrace();
        }
    }
    
    /**
     * 保存设置
     */
    private void saveSettings(String novelFilePath, NovelService.CommentType commentType, 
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
    
    /**
     * 静默应用当前页注释（不显示成功消息）
     */
    private void applyCurrentPageSilently() {
        try {
            // 获取当前编辑器
            Editor editor = getCurrentEditor();
            if (editor == null) {
                return; // 静默失败
            }
            
            // 获取当前文件
            VirtualFile virtualFile = getCurrentVirtualFile();
            if (virtualFile == null) {
                return; // 静默失败
            }
            
            // 检查是否有必要的数据
            if (novelFilePath == null || paginationManager == null) {
                return; // 静默失败
            }
            
            // 应用当前页的注释
            applyCommentsToEditor(editor, virtualFile);
            
        } catch (Exception ex) {
            // 静默处理异常，不显示错误消息
            ex.printStackTrace();
        }
    }
    
    private void applyCurrentPage() {
        try {
            // 获取当前编辑器
            Editor editor = getCurrentEditor();
            if (editor == null) {
//                Messages.showErrorDialog("请先打开一个Java文件", "错误");
                return;
            }
            
            // 获取当前文件
            VirtualFile virtualFile = getCurrentVirtualFile();
            if (virtualFile == null) {
//                Messages.showErrorDialog("无法获取当前文件", "错误");
                return;
            }
            
            // 检查是否有必要的数据
            if (novelFilePath == null || paginationManager == null) {
//                Messages.showErrorDialog("请先配置小说文件和参数", "错误");
                return;
            }
            
            // 应用当前页的注释
            applyCommentsToEditor(editor, virtualFile);
            
//            Messages.showInfoMessage("第" + currentPage + "页的注释已成功应用到代码中！", "成功");
            
        } catch (Exception ex) {
            Messages.showErrorDialog("应用注释时发生错误: " + ex.getMessage(), "错误");
            ex.printStackTrace();
        }
    }
    
    private Editor getCurrentEditor() {
        return EditorUtils.getCurrentEditor(project);
    }
    
    private VirtualFile getCurrentVirtualFile() {
        return EditorUtils.getCurrentVirtualFile(project);
    }
    
    private void applyCommentsToEditor(Editor editor, VirtualFile virtualFile) throws IOException {
        NovelService novelService = new NovelService();
        
        // 读取小说文件
        String novelContent = novelService.readNovelFile(novelFilePath);
        
        // 解析小说段落
        java.util.List<String> paragraphs = novelService.parseNovelText(novelContent);
        
        // 获取当前文档内容
        Document document = editor.getDocument();
        String originalCode = document.getText();
        
        // 先删除现有注释，然后插入新注释
        String cleanedCode = removeExistingComments(originalCode, commentType);
        
        // 使用自动分页功能应用当前页
        String resultCode = novelService.distributeNovelToCodeAutoPagination(
            cleanedCode, paragraphs, commentType, distributionRatio, maxCommentLength, currentPage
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
     * 删除现有注释
     */
    private String removeExistingComments(String code, NovelService.CommentType commentType) {
        String[] lines = code.split("\n");
        StringBuilder result = new StringBuilder();
        
        boolean inMultiLineComment = false;
        
        for (String line : lines) {
            String trimmedLine = line.trim();
            
            // 处理多行注释的开始和结束
            if (commentType == NovelService.CommentType.MULTI_LINE || commentType == NovelService.CommentType.JAVA_DOC) {
                if (trimmedLine.startsWith("/*")) {
                    inMultiLineComment = true;
                    // 检查是否在同一行结束
                    if (trimmedLine.endsWith("*/")) {
                        inMultiLineComment = false;
                    }
                    continue; // 跳过这一行
                }
                
                if (inMultiLineComment) {
                    if (trimmedLine.endsWith("*/")) {
                        inMultiLineComment = false;
                    }
                    continue; // 跳过多行注释中的行
                }
            }
            
            // 处理单行注释
            boolean shouldSkip = false;
            switch (commentType) {
                case SINGLE_LINE:
                    // 删除单行注释 //
                    if (trimmedLine.startsWith("//")) {
                        shouldSkip = true;
                    }
                    break;
                case MULTI_LINE:
                    // 单行多行注释 /* ... */
                    if (trimmedLine.startsWith("/*") && trimmedLine.endsWith("*/")) {
                        shouldSkip = true;
                    }
                    break;
                case JAVA_DOC:
                    // 单行JavaDoc注释 /** ... */
                    if (trimmedLine.startsWith("/**") && trimmedLine.endsWith("*/")) {
                        shouldSkip = true;
                    }
                    break;
            }
            
            // 如果不是注释行，保留该行
            if (!shouldSkip) {
                result.append(line).append("\n");
            }
        }
        
        return result.toString();
    }
    
    private void refreshData() {
        // 刷新分页数据
        if (novelFilePath != null && paginationManager != null) {
            updateUI();
        } else {
            // 如果没有数据，尝试从配置对话框获取数据
            try {
                // 尝试从项目设置中获取上次的配置
                String lastNovelPath = getLastNovelPath();
                if (lastNovelPath != null && !lastNovelPath.isEmpty()) {
                    // 重新加载数据
                    loadNovelData(lastNovelPath);
                } else {
//                    Messages.showInfoMessage("请先通过主功能配置小说文件", "提示");
                }
            } catch (Exception ex) {
//                Messages.showErrorDialog("刷新失败: " + ex.getMessage(), "错误");
            }
        }
    }
    
    private String getLastNovelPath() {
        try {
            // 从项目设置中获取上次使用的小说文件路径
            NovelSettingsManager settingsManager = NovelSettingsManager.getInstance(project);
            return settingsManager.getLastNovelPath();
        } catch (Exception ex) {
            // 忽略设置管理器错误
            ex.printStackTrace();
        }
        return null;
    }
    
    public void loadNovelData(String novelPath) {
        try {
            NovelSettingsManager settingsManager = NovelSettingsManager.getInstance(project);
            
            NovelService novelService = new NovelService();
            String novelContent = novelService.readNovelFile(novelPath);
            java.util.List<String> paragraphs = novelService.parseNovelText(novelContent);
            
            // 使用保存的参数或默认参数
            int distributionRatio = settingsManager.getLastDistributionRatio();
            int maxCommentLength = settingsManager.getLastMaxCommentLength();
            NovelService.CommentType commentType = settingsManager.getLastCommentType();
            
            // 预处理所有注释段落，分割长段落
            java.util.List<String> allComments = new ArrayList<>();
            for (String paragraph : paragraphs) {
                java.util.List<String> commentParts = CommentUtils.splitLongParagraph(paragraph, maxCommentLength);
                allComments.addAll(commentParts);
            }

            Editor currentEditor = getCurrentEditor();
            String actualCode = currentEditor.getDocument().getText();

            CodeAnalyzer.CodeAnalysisResult analysis = CodeAnalyzer.analyzeCode(actualCode);

            int commentsPerPage = CodeAnalyzer.calculateCommentsPerPage(analysis.getAllClassLines(), distributionRatio, allComments.size());

            
            // 创建分页管理器
            NovelPaginationManager paginationManager = new NovelPaginationManager(allComments, commentsPerPage);
            
            // 设置数据
            setData(novelPath, commentType, distributionRatio, maxCommentLength, paginationManager);

            codeAnalysisLabel.setText("代码分析: " + analysis.toString());
            
        } catch (Exception ex) {
//            Messages.showErrorDialog("加载小说数据失败: " + ex.getMessage(), "错误");
        }
    }
    
    private void updateUI() {
        if (paginationManager != null) {
            currentPageLabel.setText("当前页: " + currentPage + " / " + paginationManager.getTotalPages());
            totalPagesLabel.setText("总页数: " + paginationManager.getTotalPages());
            totalCommentsLabel.setText("总注释数: " + paginationManager.getTotalComments());
            
            // 更新跳转范围
            SpinnerNumberModel jumpModel = (SpinnerNumberModel) jumpPageSpinner.getModel();
            jumpModel.setMaximum(paginationManager.getTotalPages());
            jumpPageSpinner.setValue(currentPage);
        }
        updateButtonStates();
    }
    
    private void updateButtonStates() {
        if (paginationManager != null) {
            prevPageButton.setEnabled(currentPage > 1);
            nextPageButton.setEnabled(currentPage < paginationManager.getTotalPages());
            jumpPageButton.setEnabled(paginationManager.getTotalPages() > 0);
            applyButton.setEnabled(paginationManager.getTotalPages() > 0);
        } else {
            prevPageButton.setEnabled(false);
            nextPageButton.setEnabled(false);
            jumpPageButton.setEnabled(false);
            applyButton.setEnabled(false);
        }
        
        // 备份按钮始终可用（只要有文件打开）
        Editor editor = getCurrentEditor();
        VirtualFile virtualFile = getCurrentVirtualFile();
        backupButton.setEnabled(editor != null && virtualFile != null);
    }
    
    /**
     * 备份原代码方法
     */
    private void backupOriginalCode() {
        try {
            // 获取当前编辑器
            Editor editor = getCurrentEditor();
            if (editor == null) {
//                Messages.showErrorDialog("请先打开一个文件", "错误");
                return;
            }
            
            // 获取当前文件
            VirtualFile virtualFile = getCurrentVirtualFile();
            if (virtualFile == null) {
//                Messages.showErrorDialog("无法获取当前文件", "错误");
                return;
            }
            
            // 获取当前文件内容
            String currentCode = editor.getDocument().getText();
            if (currentCode == null || currentCode.trim().isEmpty()) {
//                Messages.showInfoMessage("文件内容为空，无法备份", "提示");
                return;
            }
            
            // 备份代码到缓存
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
    
    /**
     * 恢复原代码方法
     */
    private void restoreOriginalCode() {
        try {
            // 获取当前编辑器
            Editor editor = getCurrentEditor();
            if (editor == null) {
//                Messages.showErrorDialog("请先打开一个Java文件", "错误");
                return;
            }
            
            // 获取当前文件
            VirtualFile virtualFile = getCurrentVirtualFile();
            if (virtualFile == null) {
//                Messages.showErrorDialog("无法获取当前文件", "错误");
                return;
            }
            
            // 直接调用恢复方法
            restoreOriginalCodeDirectly(project, editor, virtualFile);
            
        } catch (Exception ex) {
//            Messages.showErrorDialog("恢复代码时发生错误: " + ex.getMessage(), "错误");
            ex.printStackTrace();
        }
    }
    
    /**
     * 直接恢复原代码（不通过Action）
     */
    private void restoreOriginalCodeDirectly(Project project, Editor editor, VirtualFile virtualFile) {
        try {
            // 获取当前文档
            Document document = editor.getDocument();
            
            // 尝试从缓存恢复
            String originalCode = tryRestoreFromCache(virtualFile);
            
            if (originalCode != null) {
                // 从缓存恢复
                applyCodeChange(project, document, virtualFile, originalCode);
//                Messages.showInfoMessage("代码已成功从缓存恢复到最初样式！", "恢复成功");
            } else {
                // 没有找到缓存
//                Messages.showErrorDialog(
//                    "未找到缓存的原始代码，无法恢复。\n" +
//                    "文件路径: " + virtualFile.getPath() + "\n\n" +
//                    "可能的原因：\n" +
//                    "1. 该文件还没有使用过小说注释功能\n" +
//                    "2. 缓存已被清除\n" +
//                    "3. IDE重启后缓存丢失",
//                    "缓存不存在"
//                );
            }
            
        } catch (Exception ex) {
//            Messages.showErrorDialog("恢复代码时发生错误: " + ex.getMessage(), "错误");
            ex.printStackTrace();
        }
    }
    
    /**
     * 尝试从缓存恢复
     */
    private String tryRestoreFromCache(VirtualFile virtualFile) {
        try {
            String filePath = virtualFile.getPath();
            CodeCacheManager cacheManager = CodeCacheManager.getInstance(project);
            return cacheManager.getOriginalCode(filePath);
        } catch (Exception e) {
            // 忽略缓存读取错误
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * 应用代码更改
     */
    private void applyCodeChange(Project project, Document document, VirtualFile virtualFile, String newCode) {
        WriteCommandAction.runWriteCommandAction(project, () -> {
            // 设置新代码
            document.setText(newCode);
            
            // 保存文件
            PsiDocumentManager.getInstance(project).commitDocument(document);
            
            // 刷新文件
            virtualFile.refresh(false, false);
        });
    }
    
    /**
     * 测试功能方法
     */
    private void testFunctionality() {
        // 测试编辑器工具
        NovelNavigationTest.testEditorUtils(project);
        
        // 测试导航功能
        NovelNavigationTest.testNavigation(project);
        
        // 测试快捷键功能
        NovelNavigationTest.testShortcuts(project);
        
        // 测试基于类内行数的每页注释数计算
        ClassBasedCommentsTest.testClassBasedCommentsCalculation(project);
        
        // 显示系统文件选择功能说明
        showSystemFileChooserInfo();
    }
    
    /**
     * 显示系统文件选择功能说明
     */
    private void showSystemFileChooserInfo() {
        StringBuilder message = new StringBuilder("IntelliJ IDEA平台文件选择功能:\n\n");
        message.append("✅ 使用IntelliJ IDEA平台的FileChooser\n");
        message.append("✅ 与IDE界面风格完全一致\n");
        message.append("✅ 支持IDE原生的导航和搜索功能\n");
        message.append("✅ 文件过滤（仅显示TXT文件）\n");
        message.append("✅ 自动设置初始目录为用户主目录\n");
        message.append("✅ 支持项目文件系统集成\n\n");
        message.append("请点击浏览按钮体验IDE原生的文件选择界面。");
        
        Messages.showInfoMessage(message.toString(), "IDE文件选择功能");
    }
    
    public JPanel getContent() {
        return mainPanel;
    }
    
    // 设置数据的方法
    public void setData(String novelFilePath, NovelService.CommentType commentType, 
                       int distributionRatio, int maxCommentLength, NovelPaginationManager paginationManager) {
        this.novelFilePath = novelFilePath;
        this.commentType = commentType;
        this.distributionRatio = distributionRatio;
        this.maxCommentLength = maxCommentLength;
        this.paginationManager = paginationManager;
        this.currentPage = 1;
        updateUI();
    }
    
    public int getCurrentPage() {
        return currentPage;
    }
    
    public NovelPaginationManager getPaginationManager() {
        return paginationManager;
    }
} 