package com.dhy.annotale;

import com.dhy.annotale.manager.NovelPaginationManager;
import com.dhy.annotale.util.CommentUtils;
import com.dhy.annotale.util.EditorUtils;
import com.dhy.annotale.util.FileEncodingUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import com.intellij.openapi.editor.Editor;

public class NovelConfigDialog extends DialogWrapper {
    
    private final Project project;
    private final Editor editor;
    
    private JBTextField novelFilePathField;
    private JComboBox<NovelService.CommentType> commentTypeComboBox;
    private JSpinner distributionRatioSpinner;
    private JSpinner maxCommentLengthSpinner;
    private JSpinner currentPageSpinner;
    private JLabel totalPagesLabel;
    private JLabel totalCommentsLabel;
    private JLabel codeAnalysisLabel;
    private JLabel autoCommentsPerPageLabel;
    
    public NovelConfigDialog(Project project, Editor editor) {
        super(project);
        this.project = project;
        this.editor = editor;
        init();
        setTitle("小说注释配置");
    }
    
    @Override
    protected @Nullable JComponent createCenterPanel() {
        // 创建UI组件
        novelFilePathField = new JBTextField();
        commentTypeComboBox = new JComboBox<>(NovelService.CommentType.values());
        distributionRatioSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        maxCommentLengthSpinner = new JSpinner(new SpinnerNumberModel(100, 10, 500, 10));
        currentPageSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        
        // 创建标签
        totalPagesLabel = new JLabel("总页数: 0");
        totalCommentsLabel = new JLabel("总注释数: 0");
        codeAnalysisLabel = new JLabel("代码分析: 等待分析...");
        autoCommentsPerPageLabel = new JLabel("自动计算: 等待计算...");
        
        // 添加文件信息标签   只是添加了语言展示
        JLabel fileInfoLabel = new JLabel("文件信息: 等待选择文件...");
        fileInfoLabel.setForeground(new Color(100, 150, 100)); // 绿色文字
        
        // 添加文件选择按钮
        JButton browseButton = new JButton("浏览");
        browseButton.addActionListener(e -> browseNovelFile());
        
        // 添加预览按钮
        JButton previewButton = new JButton("预览分布");
        previewButton.addActionListener(e -> showPreview());
        
        // 添加刷新按钮
        JButton refreshButton = new JButton("刷新分页");
        refreshButton.addActionListener(e -> refreshPagination());
        
        JPanel filePanel = new JPanel(new BorderLayout());
        filePanel.add(novelFilePathField, BorderLayout.CENTER);
        filePanel.add(browseButton, BorderLayout.EAST);
        
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.add(filePanel, BorderLayout.CENTER);
        buttonPanel.add(previewButton, BorderLayout.SOUTH);
        
        // 分页信息面板
        JPanel paginationPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        paginationPanel.add(new JLabel("当前页码:"));
        paginationPanel.add(currentPageSpinner);
        paginationPanel.add(new JLabel("每页注释数:"));
        paginationPanel.add(autoCommentsPerPageLabel);
        
//        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        infoPanel.add(fileInfoLabel);
        infoPanel.add(totalPagesLabel);
        infoPanel.add(totalCommentsLabel);
        infoPanel.add(codeAnalysisLabel);
        
        // 构建表单
        JPanel panel = FormBuilder.createFormBuilder()
                .addLabeledComponent(new JBLabel("小说文件路径:"), buttonPanel)
                .addLabeledComponent(new JBLabel("注释类型:"), commentTypeComboBox)
                .addLabeledComponent(new JBLabel("分布比例 (每N行代码插入一个注释):"), distributionRatioSpinner)
                .addLabeledComponent(new JBLabel("最大注释长度:"), maxCommentLengthSpinner)
                .addSeparator()
                .addLabeledComponent(new JBLabel("分页设置:"), paginationPanel)
                .addLabeledComponent(new JBLabel("分页信息:"), infoPanel)
                .addLabeledComponent(new JBLabel(""), refreshButton)
                .addComponentFillVertically(new JPanel(), 0)
                .getPanel();
        
        panel.setPreferredSize(new Dimension(500, 400));
        return panel;
    }
    
    private void browseNovelFile() {
        // 使用IntelliJ IDEA平台的FileChooser
        com.intellij.openapi.fileChooser.FileChooser.chooseFile(
            com.intellij.openapi.fileChooser.FileChooserDescriptorFactory.createSingleFileDescriptor("txt")
                .withTitle("选择小说文件")
                .withDescription("请选择一个TXT格式的小说文件")
                .withRoots(com.intellij.openapi.vfs.LocalFileSystem.getInstance().findFileByPath(System.getProperty("user.home")))
                .withFileFilter(virtualFile -> virtualFile.isDirectory() || virtualFile.getName().toLowerCase().endsWith(".txt")),
            project,
            null,
            virtualFile -> {
                if (virtualFile != null) {
                    String filePath = virtualFile.getPath();
                    novelFilePathField.setText(filePath);

                    // 显示文件信息
                    showFileInfo(filePath);

                    // 自动刷新分页信息
                    refreshPagination();
                }
            }
        );
    }
    
    private void showFileInfo(String filePath) {
        try {
            NovelService novelService = new NovelService();
            FileEncodingUtils.FileInfo fileInfo = novelService.getFileInfo(filePath);
            
            // 更新文件信息标签
            JLabel fileInfoLabel = findFileInfoLabel();
            if (fileInfoLabel != null) {
                fileInfoLabel.setText("文件信息: " + fileInfo.toString());
                
                // 根据文件大小设置颜色
                if (fileInfo.getFileSize() > 10 * 1024 * 1024) { // 大于10MB
                    fileInfoLabel.setForeground(new Color(255, 100, 100)); // 红色警告
                } else if (fileInfo.getFileSize() > 5 * 1024 * 1024) { // 大于5MB
                    fileInfoLabel.setForeground(new Color(255, 165, 0)); // 橙色警告
                } else {
                    fileInfoLabel.setForeground(new Color(100, 150, 100)); // 绿色正常
                }
            }
            
        } catch (Exception ex) {
            JLabel fileInfoLabel = findFileInfoLabel();
            if (fileInfoLabel != null) {
                fileInfoLabel.setText("文件信息: 读取失败 - " + ex.getMessage());
                fileInfoLabel.setForeground(new Color(255, 100, 100)); // 红色错误
            }
        }
    }
    
//    private JLabel findFileInfoLabel() {
//        // 查找文件信息标签
//        for (java.awt.Component comp : getContentPane().getComponents()) {
//            if (comp instanceof JPanel) {
//                JPanel panel = (JPanel) comp;
//                for (java.awt.Component child : panel.getComponents()) {
//                    if (child instanceof JLabel) {
//                        JLabel label = (JLabel) child;
//                        if (label.getText().contains("文件信息")) {
//                            return label;
//                        }
//                    }
//                }
//            }
//        }
//        return null;
//    }

    private JLabel findFileInfoLabel() {
        return findLabelRecursively(getContentPane());
    }

    private JLabel findLabelRecursively(Container parent) {
        for (Component comp : parent.getComponents()) {
            // 直接找到目标标签
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                if (label.getText() != null && label.getText().contains("文件信息")) {
                    return label;
                }
            }
            // 递归搜索嵌套容器
            if (comp instanceof Container) {
                JLabel result = findLabelRecursively((Container) comp);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
    
    private void refreshPagination() {
        String filePath = novelFilePathField.getText().trim();
        if (filePath.isEmpty()) {
            Messages.showErrorDialog("请先选择小说文件", "错误");
            return;
        }
        
        try {
            NovelService novelService = new NovelService();
            String novelContent = novelService.readNovelFile(filePath);
            List<String> paragraphs = novelService.parseNovelText(novelContent);
            
            int maxCommentLength = (Integer) maxCommentLengthSpinner.getValue();
            int distributionRatio = (Integer) distributionRatioSpinner.getValue();
            
            // 获取实际的代码内容
            String actualCode = editor.getDocument().getText();
            CodeAnalyzer.CodeAnalysisResult analysis = CodeAnalyzer.analyzeCode(actualCode);

            VirtualFile virtualFile = EditorUtils.getCurrentVirtualFile(project);
            // 缓存原始代码（如果还没有缓存的话）
            if (virtualFile != null) {
                EditorUtils.cacheOriginalCode(project, virtualFile, actualCode);
            }
            
            // 预处理所有注释段落，分割长段落
            List<String> allComments = new ArrayList<>();
            for (String paragraph : paragraphs) {
                List<String> commentParts = CommentUtils.splitLongParagraph(paragraph, maxCommentLength);
                allComments.addAll(commentParts);
            }
            
            // 基于类内总行数和分布比例计算每页注释数
            int classLines = analysis.getAllClassLines(); // 类内总行数
            int commentsPerPage;
            
            if (classLines <= 0) {
                commentsPerPage = 1; // 如果没有类内行数，默认每页1个注释
            } else {
                // 每页注释数 = 类内总行数 ÷ 分布比例
                commentsPerPage = Math.max(1, classLines / distributionRatio);
            }
            
            // 使用分页管理器
            NovelPaginationManager paginationManager = new NovelPaginationManager(allComments, commentsPerPage);
            
            // 更新UI显示
            totalCommentsLabel.setText("总注释数: " + paginationManager.getTotalComments());
            totalPagesLabel.setText("总页数: " + paginationManager.getTotalPages());
            codeAnalysisLabel.setText("代码分析: " + analysis.toString());
            autoCommentsPerPageLabel.setText("每页注释数: " + commentsPerPage + " 个 (类内" + classLines + "行 ÷ 分布比例" + distributionRatio + ")");
            
            // 调整当前页码的范围
            SpinnerNumberModel pageModel = (SpinnerNumberModel) currentPageSpinner.getModel();
            pageModel.setMaximum(paginationManager.getTotalPages());
            if ((Integer) currentPageSpinner.getValue() > paginationManager.getTotalPages()) {
                currentPageSpinner.setValue(paginationManager.getTotalPages() > 0 ? paginationManager.getTotalPages() : 1);
            }
            
            // 显示成功消息  todo 展示ui注释
//            Messages.showInfoMessage("分页信息已更新！\n" +
//                "总注释数: " + paginationManager.getTotalComments() + "\n" +
//                "总页数: " + paginationManager.getTotalPages() + "\n" +
//                "每页注释数: " + commentsPerPage + " 个\n" +
//                "计算逻辑: 类内" + classLines + "行 ÷ 分布比例" + distributionRatio + "\n" +
//                "预计每页插入位置: 每" + distributionRatio + "行插入一个注释", "刷新成功");
            
        } catch (Exception ex) {
            totalPagesLabel.setText("总页数: 0");
            totalCommentsLabel.setText("总注释数: 0");
            codeAnalysisLabel.setText("代码分析: 分析失败");
            autoCommentsPerPageLabel.setText("每页注释数: 计算失败");
            Messages.showErrorDialog("刷新分页失败: " + ex.getMessage(), "错误");
        }
    }
    
    private void showPreview() {
        String filePath = novelFilePathField.getText().trim();
        if (filePath.isEmpty()) {
            Messages.showErrorDialog("请先选择小说文件", "错误");
            return;
        }
        
        try {
            NovelService novelService = new NovelService();
            String novelContent = novelService.readNovelFile(filePath);
            List<String> paragraphs = novelService.parseNovelText(novelContent);
            
            int distributionRatio = (Integer) distributionRatioSpinner.getValue();
            int currentPage = (Integer) currentPageSpinner.getValue();
            int maxCommentLength = (Integer) maxCommentLengthSpinner.getValue();
            
            // 获取实际的代码内容
            String actualCode = editor.getDocument().getText();
            
            // 预处理所有注释段落，分割长段落
            List<String> allComments = new ArrayList<>();
            for (String paragraph : paragraphs) {
                List<String> commentParts = CommentUtils.splitLongParagraph(paragraph, maxCommentLength);
                allComments.addAll(commentParts);
            }

            // 分析代码
            CodeAnalyzer.CodeAnalysisResult analysis = CodeAnalyzer.analyzeCode(actualCode);

            // 基于类内总行数和分布比例计算每页注释数
            int classLines = analysis.getAllClassLines(); // 类内总行数
            int commentsPerPage;
            
            if (classLines <= 0) {
                commentsPerPage = 1; // 如果没有类内行数，默认每页1个注释
            } else {
                // 每页注释数 = 类内总行数 ÷ 分布比例
                commentsPerPage = Math.max(1, classLines / distributionRatio);
            }
            
            // 使用分页管理器
            NovelPaginationManager paginationManager = new NovelPaginationManager(allComments, commentsPerPage);
            NovelPaginationManager.PageInfo pageInfo = paginationManager.getPageInfo(currentPage);
            
            // 获取当前页的注释
            List<String> currentPageComments = paginationManager.getCommentsForPage(currentPage);
            

            
            StringBuilder preview = new StringBuilder();
            preview.append("预览信息:\n\n");
            preview.append("代码分析: ").append(analysis.toString()).append("\n");
            preview.append("小说段落总数: ").append(paragraphs.size()).append("\n");
            preview.append("注释片段总数: ").append(paginationManager.getTotalComments()).append("\n");
            preview.append("总页数: ").append(paginationManager.getTotalPages()).append("\n");
            preview.append("当前页: ").append(pageInfo.toString()).append("\n");
            preview.append("分布比例: 每").append(distributionRatio).append("行代码插入一个注释\n");
            preview.append("每页注释数: ").append(commentsPerPage).append("\n");
            preview.append("预计插入位置: ");
            
            for (int i = 1; i <= Math.min(10, currentPageComments.size()); i++) {
                int position = i * distributionRatio;
                preview.append(position).append("行");
                if (i < Math.min(10, currentPageComments.size())) {
                    preview.append(", ");
                }
            }
            
            if (currentPageComments.size() > 10) {
                preview.append("...");
            }
            
            preview.append("\n\n当前页注释片段:\n");
            for (int i = 0; i < currentPageComments.size(); i++) {
                preview.append(i + 1).append(". ").append(currentPageComments.get(i)).append("\n");
            }
            
            Messages.showInfoMessage(preview.toString(), "分布预览");
            
        } catch (Exception ex) {
            Messages.showErrorDialog("预览失败: " + ex.getMessage(), "错误");
        }
    }
    
    @Override
    protected ValidationInfo doValidate() {
        String filePath = novelFilePathField.getText().trim();
        if (filePath.isEmpty()) {
            return new ValidationInfo("请选择小说文件", novelFilePathField);
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            return new ValidationInfo("文件不存在", novelFilePathField);
        }
        
        if (!file.canRead()) {
            return new ValidationInfo("无法读取文件", novelFilePathField);
        }
        
        return null;
    }
    
    // Getter方法
    public String getNovelFilePath() {
        return novelFilePathField.getText().trim();
    }
    
    public NovelService.CommentType getCommentType() {
        return (NovelService.CommentType) commentTypeComboBox.getSelectedItem();
    }
    
    public int getDistributionRatio() {
        return (Integer) distributionRatioSpinner.getValue();
    }
    
    public int getMaxCommentLength() {
        return (Integer) maxCommentLengthSpinner.getValue();
    }
    
    public int getCurrentPage() {
        return (Integer) currentPageSpinner.getValue();
    }
    
    public int getCommentsPerPage() {
        return (Integer) distributionRatioSpinner.getValue(); // 改为返回分布比例
    }
} 