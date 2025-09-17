package com.dhy.annotale.test;

import com.dhy.annotale.NovelService;

/**
 * 注释删除功能测试类
 */
public class CommentRemovalTest {
    
    public static void main(String[] args) {
        testCommentRemoval();
    }
    
    public static void testCommentRemoval() {
        System.out.println("=== 注释删除功能测试 ===");
        
        // 测试代码示例
        String testCode = """
            package com.example;
            
            import org.springframework.web.bind.annotation.*;
            
            // 这是单行注释
            @RestController
            public class TestController {
                
                /* 这是多行注释
                   第二行
                   第三行 */
                
                /** 这是JavaDoc注释
                 * 第二行
                 * 第三行 */
                @GetMapping("/test")
                public String test() {
                    // 方法内的注释
                    return "Hello World";
                }
                
                // 另一个单行注释
                private void helper() {
                    /* 单行多行注释 */
                }
            }
            """;
        
        System.out.println("原始代码:");
        System.out.println(testCode);
        System.out.println("=".repeat(50));
        
        // 测试单行注释删除
        String singleLineRemoved = removeComments(testCode, NovelService.CommentType.SINGLE_LINE);
        System.out.println("删除单行注释后:");
        System.out.println(singleLineRemoved);
        System.out.println("=".repeat(50));
        
        // 测试多行注释删除
        String multiLineRemoved = removeComments(testCode, NovelService.CommentType.MULTI_LINE);
        System.out.println("删除多行注释后:");
        System.out.println(multiLineRemoved);
        System.out.println("=".repeat(50));
        
        // 测试JavaDoc注释删除
        String javaDocRemoved = removeComments(testCode, NovelService.CommentType.JAVA_DOC);
        System.out.println("删除JavaDoc注释后:");
        System.out.println(javaDocRemoved);
    }
    
    /**
     * 删除注释的测试方法
     */
    private static String removeComments(String code, NovelService.CommentType commentType) {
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
} 