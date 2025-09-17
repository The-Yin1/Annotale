package com.dhy.annotale;

import com.dhy.annotale.manager.NovelPaginationManager;
import com.dhy.annotale.util.CommentUtils;
import com.dhy.annotale.util.FileEncodingUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class NovelService {
    
    /**
     * 注释类型枚举
     */
    public enum CommentType {
        SINGLE_LINE("//"),      // 单行注释
        MULTI_LINE("/* */"),    // 多行注释
        JAVA_DOC("/** */");     // JavaDoc注释
        
        private final String pattern;
        
        CommentType(String pattern) {
            this.pattern = pattern;
        }
        
        public String getPattern() {
            return pattern;
        }
    }
    
    /**
     * 解析小说文本，按段落分割
     */
    public List<String> parseNovelText(String novelText) {
        List<String> paragraphs = new ArrayList<>();
        
        // 按段落分割（空行或章节标题）
        String[] lines = novelText.split("\n");
        StringBuilder currentParagraph = new StringBuilder();
        
        for (String line : lines) {
            line = line.trim();
            
            // 跳过空行
            if (line.isEmpty()) {
                if (currentParagraph.length() > 0) {
                    String paragraph = CommentUtils.cleanParagraph(currentParagraph.toString());
                    if (CommentUtils.isValidComment(paragraph)) {
                        paragraphs.add(paragraph);
                    }
                    currentParagraph.setLength(0);
                }
                continue;
            }
            
            // 检查是否是章节标题（以数字开头或包含"第"、"章"等）
            if (isChapterTitle(line)) {
                if (currentParagraph.length() > 0) {
                    String paragraph = CommentUtils.cleanParagraph(currentParagraph.toString());
                    if (CommentUtils.isValidComment(paragraph)) {
                        paragraphs.add(paragraph);
                    }
                    currentParagraph.setLength(0);
                }
                // 章节标题也作为注释
                if (CommentUtils.isValidComment(line)) {
                    paragraphs.add(line);
                }
                continue;
            }
            
            currentParagraph.append(line).append(" ");
        }
        
        // 添加最后一个段落
        if (currentParagraph.length() > 0) {
            String paragraph = CommentUtils.cleanParagraph(currentParagraph.toString());
            if (CommentUtils.isValidComment(paragraph)) {
                paragraphs.add(paragraph);
            }
        }
        
        return paragraphs;
    }
    
    /**
     * 判断是否是章节标题
     */
    private boolean isChapterTitle(String line) {
        // 匹配章节标题模式
        Pattern chapterPattern = Pattern.compile("^第[一二三四五六七八九十百千万\\d]+[章节].*|^[\\d]+[章节].*|^[一二三四五六七八九十]+[章节].*");
        return chapterPattern.matcher(line).matches();
    }
    
    /**
     * 将段落转换为注释
     */
    public String convertToComment(String paragraph, CommentType commentType) {
        switch (commentType) {
            case SINGLE_LINE:
                return "// " + paragraph;
            case MULTI_LINE:
                return "/* " + paragraph + " */";
            case JAVA_DOC:
                return "/** " + paragraph + " */";
            default:
                return "// " + paragraph;
        }
    }
    
    /**
     * 读取小说文件
     */
    public String readNovelFile(String filePath) throws IOException {
        try {
            // 使用新的文件编码工具
            return FileEncodingUtils.readFileContent(filePath);
        } catch (IOException e) {
            // 如果新方法失败，尝试使用旧方法作为备选
            return readNovelFileLegacy(filePath);
        }
    }

    /**
     * 旧的文件读取方法（作为备选）
     */
    private String readNovelFileLegacy(String filePath) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
    
    /**
     * 获取文件信息
     */
    public FileEncodingUtils.FileInfo getFileInfo(String filePath) throws IOException {
        return FileEncodingUtils.getFileInfo(filePath);
    }
    
    /**
     * 分块读取大文件  // todo 该方法还没有使用
     */
    public List<String> readNovelFileInChunks(String filePath, int chunkSize) throws IOException {
        return FileEncodingUtils.readFileInChunks(filePath, chunkSize);
    }
    
    /**
     * 将小说内容分散到代码中
     */
    public String distributeNovelToCode(String codeContent, List<String> novelParagraphs, 
                                      CommentType commentType, int distributionRatio, int maxCommentLength) {
        String[] codeLines = codeContent.split("\n");
        List<String> resultLines = new ArrayList<>();
        
        // 预处理所有注释段落，分割长段落
        List<String> allComments = new ArrayList<>();
        for (String paragraph : novelParagraphs) {
            List<String> commentParts = CommentUtils.splitLongParagraph(paragraph, maxCommentLength);
            allComments.addAll(commentParts);
        }
        
        int commentIndex = 0;
        int lineCounter = 0;
        
        for (String codeLine : codeLines) {
            resultLines.add(codeLine);
            lineCounter++;
            
            // 根据分布比例添加注释
            if (lineCounter % distributionRatio == 0 && commentIndex < allComments.size()) {
                String comment = convertToComment(allComments.get(commentIndex), commentType);
                resultLines.add(comment);
                commentIndex++;
            }
        }
        
        // 如果还有剩余的注释，添加到末尾
        while (commentIndex < allComments.size()) {
            String comment = convertToComment(allComments.get(commentIndex), commentType);
            resultLines.add(comment);
            commentIndex++;
        }
        
        return String.join("\n", resultLines);
    }
    
    /**
     * 重载方法，保持向后兼容
     */
    public String distributeNovelToCode(String codeContent, List<String> novelParagraphs, 
                                      CommentType commentType, int distributionRatio) {
        return distributeNovelToCode(codeContent, novelParagraphs, commentType, distributionRatio, 100);
    }
    
    /**
     * 将小说内容分散到代码中（分页版本）
     */
    public String distributeNovelToCodeWithPagination(
        String codeContent, List<String> novelParagraphs, 
        CommentType commentType, int distributionRatio, 
        int maxCommentLength, int currentPage, int commentsPerPage) {

        String[] codeLines = codeContent.split("\n");
        List<String> resultLines = new ArrayList<>();

        // 预处理所有注释段落，分割长段落
        List<String> allComments = new ArrayList<>();
        for (String paragraph : novelParagraphs) {
            List<String> commentParts = CommentUtils.splitLongParagraph(paragraph, maxCommentLength);
            allComments.addAll(commentParts);
        }
        NovelPaginationManager paginationManager = new NovelPaginationManager(allComments, commentsPerPage);
        List<String> currentPageComments = paginationManager.getCommentsForPage(currentPage);

        // 找到类体的范围
        int classStart = -1, classEnd = -1, braceCount = 0;
        for (int i = 0; i < codeLines.length; i++) {
            String line = codeLines[i].trim();
            if (classStart == -1 && (line.startsWith("public class ") || line.startsWith("class ") || line.startsWith("interface "))) {
                // 找到类声明，找第一个{
                for (int j = i; j < codeLines.length; j++) {
                    if (codeLines[j].contains("{")) {
                        classStart = j;
                        braceCount = 1;
                        // 向后找classEnd
                        for (int k = j + 1; k < codeLines.length; k++) {
                            for (char c : codeLines[k].toCharArray()) {
                                if (c == '{') braceCount++;
                                if (c == '}') braceCount--;
                            }
                            if (braceCount == 0) {
                                classEnd = k;
                                break;
                            }
                        }
                        break;
                    }
                }
                break;
            }
        }

        int commentIndex = 0;
        int lineCounter = 0;
        for (int i = 0; i < codeLines.length; i++) {
            resultLines.add(codeLines[i]);
            // 只在类体内部插入注释
            if (classStart != -1 && classEnd != -1 && i > classStart && i < classEnd) {
                lineCounter++;
                if (lineCounter % distributionRatio == 0 && commentIndex < currentPageComments.size()) {
                    String comment = convertToComment(currentPageComments.get(commentIndex), commentType);
                    resultLines.add(comment);
                    commentIndex++;
                }
            }
        }
        // 不再在末尾补充注释
        return String.join("\n", resultLines);
    }
    
    /**
     * 获取分页信息
     */
    public NovelPaginationManager.PageInfo getPaginationInfo(List<String> novelParagraphs, int maxCommentLength, int commentsPerPage) {
        // 预处理所有注释段落，分割长段落
        List<String> allComments = new ArrayList<>();
        for (String paragraph : novelParagraphs) {
            List<String> commentParts = CommentUtils.splitLongParagraph(paragraph, maxCommentLength);
            allComments.addAll(commentParts);
        }
        
        NovelPaginationManager paginationManager = new NovelPaginationManager(allComments, commentsPerPage);
        return paginationManager.getPageInfo(1); // 返回第一页的信息作为默认
    }
    
    /**
     * 创建分页管理器
     */
    public NovelPaginationManager createPaginationManager(List<String> novelParagraphs, int maxCommentLength, int commentsPerPage) {
        // 预处理所有注释段落，分割长段落
        List<String> allComments = new ArrayList<>();
        for (String paragraph : novelParagraphs) {
            List<String> commentParts = CommentUtils.splitLongParagraph(paragraph, maxCommentLength);
            allComments.addAll(commentParts);
        }
        
        return new NovelPaginationManager(allComments, commentsPerPage);
    }
    
    /**
     * 分页信息类
     */
    public static class PaginationInfo {
        private final int totalComments;
        private final int totalPages;
        
        public PaginationInfo(int totalComments, int totalPages) {
            this.totalComments = totalComments;
            this.totalPages = totalPages;
        }
        
        public int getTotalComments() {
            return totalComments;
        }
        
        public int getTotalPages() {
            return totalPages;
        }
    }

    /**
     * 根据代码长度自动计算每页注释数
     */
    public int calculateCommentsPerPage(String codeContent, int distributionRatio, List<String> novelParagraphs, int maxCommentLength) {
        // 分析代码
        CodeAnalyzer.CodeAnalysisResult analysis = CodeAnalyzer.analyzeCode(codeContent);
        
        // 预处理注释段落
        List<String> allComments = new ArrayList<>();
        for (String paragraph : novelParagraphs) {
            List<String> commentParts = CommentUtils.splitLongParagraph(paragraph, maxCommentLength);
            allComments.addAll(commentParts);
        }
        
        // 根据代码长度和分布比例计算每页注释数
        return CodeAnalyzer.calculateCommentsPerPage(analysis.getAllClassLines(), distributionRatio, allComments.size());
    }
    
    /**
     * 将小说内容分散到代码中（自动分页版本）
     */
    public String distributeNovelToCodeAutoPagination(String codeContent, List<String> novelParagraphs, 
                                                    CommentType commentType, int distributionRatio, 
                                                    int maxCommentLength, int currentPage) {
        // 自动计算每页注释数
        int commentsPerPage = calculateCommentsPerPage(codeContent, distributionRatio, novelParagraphs, maxCommentLength);
        
        // 使用分页版本的方法
        return distributeNovelToCodeWithPagination(codeContent, novelParagraphs, commentType, 
                                                 distributionRatio, maxCommentLength, currentPage, commentsPerPage);
    }
} 