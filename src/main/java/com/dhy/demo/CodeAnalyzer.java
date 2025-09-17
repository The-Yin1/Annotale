package com.dhy.demo;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CodeAnalyzer {
    
    /**
     * 分析代码内容，统计有效的代码行数
     */
    public static CodeAnalysisResult analyzeCode(String codeContent) {
        String[] lines = codeContent.split("\n");
        List<String> validCodeLines = new ArrayList<>();
        List<String> importLines = new ArrayList<>();
        List<String> commentLines = new ArrayList<>();
        List<String> emptyLines = new ArrayList<>();
        List<String> allClassLines = new ArrayList<>();

        boolean inClass = false;
        boolean isClassDefinitionLine = false;
        int braceCount = 0;

        for (String line : lines) {
            String trimmedLine = line.trim();

            // 处理空行
            if (trimmedLine.isEmpty()) {
                emptyLines.add(line);
                if (inClass) {
                    allClassLines.add(line);
                }
                continue;
            }

            // 处理import语句
            if (trimmedLine.startsWith("import ")) {
                importLines.add(line);
                continue;
            }

            // 处理package语句
            if (trimmedLine.startsWith("package ")) {
                continue;
            }

            // 处理注释行
            if (trimmedLine.startsWith("//") || trimmedLine.startsWith("/*") ||
                    trimmedLine.startsWith("*") || trimmedLine.startsWith("*/")) {
                commentLines.add(line);
                if (inClass) {
                    allClassLines.add(line);
                }
                continue;
            }

            // 检测类/接口定义
            if (!inClass && (trimmedLine.startsWith("public class ") ||
                    trimmedLine.startsWith("class ") ||
                    trimmedLine.startsWith("public interface ") ||
                    trimmedLine.startsWith("interface "))) {
                inClass = true;
                isClassDefinitionLine = true;
            }

            // 处理类内部的所有行
            if (inClass) {
                // 统计大括号
                for (char c : line.toCharArray()) {
                    if (c == '{') {
                        braceCount++;
                    } else if (c == '}') {
                        braceCount--;
                    }
                }

                // 添加所有类内行到统计列表
                allClassLines.add(line);
                validCodeLines.add(line);

                // 检查类是否结束（只在非类定义行且大括号归零时结束）
                if (braceCount == 0 && !isClassDefinitionLine) {
                    inClass = false;
                }

                // 类定义行处理完成后重置标志
                if (isClassDefinitionLine) {
                    isClassDefinitionLine = false;
                }
            }
        }

        return new CodeAnalysisResult(
                validCodeLines.size(),
                importLines.size(),
                commentLines.size(),
                emptyLines.size(),
                lines.length,
                validCodeLines,
                allClassLines.size()
        );
    }
    
    /**
     * 根据代码长度和分布比例，自动计算每页注释数
     */
    public static int calculateCommentsPerPage(int codeLines, int distributionRatio, int totalComments) {
        if (distributionRatio <= 0 || codeLines <= 0) {
            return 10; // 默认值
        }
        
        // 计算可以插入注释的位置数量（使用类内所有行数，包括空行和注释行）
        int commentPositions = codeLines / distributionRatio;
        
        // 如果注释位置太少，增加每页注释数
        if (commentPositions < 5) {
            return Math.min(5, totalComments);
        }
        
        // 如果注释位置很多，合理分配
        if (commentPositions > totalComments) {
            return Math.min(20, totalComments); // 最多20个注释
        }
        
        // 根据分布比例和代码长度计算合适的每页注释数
//        int suggestedCommentsPerPage = Math.max(5, Math.min(20, commentPositions));
        
        return commentPositions;
    }
    
    /**
     * 代码分析结果类
     */
    public static class CodeAnalysisResult {
        private final int validCodeLines;
        private final int importLines;
        private final int commentLines;
        private final int emptyLines;
        private final int totalLines;
        private final List<String> validCodeLinesList;
        private final int allClassLines; // 新增：类内所有行数（包括空行和注释行）
        
        public CodeAnalysisResult(int validCodeLines, int importLines, int commentLines, 
                                int emptyLines, int totalLines, List<String> validCodeLinesList,
                                int allClassLines) { // 添加新参数
            this.validCodeLines = validCodeLines;
            this.importLines = importLines;
            this.commentLines = commentLines;
            this.emptyLines = emptyLines;
            this.totalLines = totalLines;
            this.validCodeLinesList = validCodeLinesList;
            this.allClassLines = allClassLines;
        }
        
        public int getValidCodeLines() {
            return validCodeLines;
        }
        
        public int getImportLines() {
            return importLines;
        }
        
        public int getCommentLines() {
            return commentLines;
        }
        
        public int getEmptyLines() {
            return emptyLines;
        }
        
        public int getTotalLines() {
            return totalLines;
        }
        
        public List<String> getValidCodeLinesList() {
            return validCodeLinesList;
        }
        
        public int getAllClassLines() {
            return allClassLines;
        }
        
        @Override
        public String toString() {
            return String.format("代码分析结果: 有效代码行=%d, import行=%d, 注释行=%d, 空行=%d, 总行数=%d, 类内总行数=%d",
                validCodeLines, importLines, commentLines, emptyLines, totalLines, allClassLines);
        }
    }
}