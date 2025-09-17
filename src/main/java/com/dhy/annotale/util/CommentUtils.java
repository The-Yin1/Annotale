package com.dhy.annotale.util;

import java.util.ArrayList;
import java.util.List;

public class CommentUtils {
    
    /**
     * 将长段落分割成适合的注释长度
     */
    public static List<String> splitLongParagraph(String paragraph, int maxLength) {
        List<String> comments = new ArrayList<>();
        
        if (paragraph.length() <= maxLength) {
            comments.add(paragraph);
            return comments;
        }
        
        // 按句子分割
        String[] sentences = paragraph.split("[。！？.!?]");
        StringBuilder currentComment = new StringBuilder();
        
        for (String sentence : sentences) {
            sentence = sentence.trim();
            if (sentence.isEmpty()) continue;
            
            // 如果当前句子加上标点符号超过最大长度，需要分割
            if (currentComment.length() + sentence.length() + 1 > maxLength) {
                if (currentComment.length() > 0) {
                    comments.add(currentComment.toString().trim());
                    currentComment.setLength(0);
                }
                
                // 如果单个句子就超过最大长度，需要进一步分割
                if (sentence.length() > maxLength) {
                    List<String> subComments = splitSentence(sentence, maxLength);
                    comments.addAll(subComments);
                } else {
                    currentComment.append(sentence).append("。");
                }
            } else {
                currentComment.append(sentence).append("。");
            }
        }
        
        // 添加最后一个注释
        if (currentComment.length() > 0) {
            comments.add(currentComment.toString().trim());
        }
        
        return comments;
    }
    
    /**
     * 分割过长的句子
     */
    private static List<String> splitSentence(String sentence, int maxLength) {
        List<String> parts = new ArrayList<>();
        
        if (sentence.length() <= maxLength) {
            parts.add(sentence);
            return parts;
        }
        
        // 按逗号、分号等分割
        String[] clauses = sentence.split("[，；,;]");
        StringBuilder currentPart = new StringBuilder();
        
        for (String clause : clauses) {
            clause = clause.trim();
            if (clause.isEmpty()) continue;
            
            if (currentPart.length() + clause.length() + 1 > maxLength) {
                if (currentPart.length() > 0) {
                    parts.add(currentPart.toString().trim());
                    currentPart.setLength(0);
                }
                
                // 如果单个子句还是太长，按字符分割
                if (clause.length() > maxLength) {
                    for (int i = 0; i < clause.length(); i += maxLength) {
                        int end = Math.min(i + maxLength, clause.length());
                        parts.add(clause.substring(i, end));
                    }
                } else {
                    currentPart.append(clause).append("，");
                }
            } else {
                currentPart.append(clause).append("，");
            }
        }
        
        if (currentPart.length() > 0) {
            parts.add(currentPart.toString().trim());
        }
        
        return parts;
    }
    
    /**
     * 清理和格式化段落文本
     */
    public static String cleanParagraph(String paragraph) {
        // 移除多余的空白字符
        paragraph = paragraph.replaceAll("\\s+", " ").trim();
        
        // 移除特殊字符（可选）
        paragraph = paragraph.replaceAll("[\\r\\n\\t]", "");
        
        return paragraph;
    }
    
    /**
     * 检查段落是否适合作为注释
     */
    public static boolean isValidComment(String paragraph) {
        if (paragraph == null || paragraph.trim().isEmpty()) {
            return false;
        }
        
        // 检查是否包含有效内容（至少包含中文字符或英文字符）
        return paragraph.matches(".*[\\u4e00-\\u9fa5a-zA-Z].*");
    }
} 