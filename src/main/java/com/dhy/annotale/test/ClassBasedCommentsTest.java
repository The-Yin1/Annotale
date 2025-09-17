package com.dhy.annotale.test;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

/**
 * 基于类内行数的每页注释数计算测试类
 */
public class ClassBasedCommentsTest {
    
    /**
     * 测试基于类内行数的每页注释数计算功能
     */
    public static void testClassBasedCommentsCalculation(Project project) {
        StringBuilder result = new StringBuilder();
        result.append("=== 基于类内行数的每页注释数计算测试 ===\n\n");
        
        // 测试不同场景
        testClassBasedComments(132, 5, result); // 您的案例
        testClassBasedComments(100, 3, result);
        testClassBasedComments(200, 10, result);
        testClassBasedComments(50, 2, result);
        testClassBasedComments(300, 15, result);
        testClassBasedComments(80, 4, result);
        
        Messages.showInfoMessage(result.toString(), "基于类内行数的每页注释数计算测试结果");
    }
    
    /**
     * 测试特定场景的每页注释数计算
     */
    private static void testClassBasedComments(int classLines, int distributionRatio, StringBuilder result) {
        result.append("类内总行数: ").append(classLines).append("\n");
        result.append("分布比例: 每").append(distributionRatio).append("行插入一个注释\n");
        
        // 计算每页注释数
        int commentsPerPage;
        if (classLines <= 0) {
            commentsPerPage = 1;
        } else {
            commentsPerPage = Math.max(1, classLines / distributionRatio);
        }
        
        result.append("- 计算出的每页注释数: ").append(commentsPerPage).append(" 个\n");
        
        // 计算实际插入位置
        result.append("- 预计插入位置: ");
        for (int i = 1; i <= Math.min(10, commentsPerPage); i++) {
            int position = i * distributionRatio;
            if (position <= classLines) {
                result.append("第").append(position).append("行");
                if (i < Math.min(10, commentsPerPage) && (i + 1) * distributionRatio <= classLines) {
                    result.append(", ");
                }
            }
        }
        
        if (commentsPerPage > 10) {
            result.append("...");
        }
        
        result.append("\n");
        
        // 验证计算逻辑
        int totalInsertPositions = classLines / distributionRatio;
        result.append("- 类内可插入位置总数: ").append(totalInsertPositions).append(" 个\n");
        result.append("- 每页注释数合理性: ");
        
        if (commentsPerPage <= totalInsertPositions) {
            result.append("✅ 合理 (每页").append(commentsPerPage).append("个 ≤ 总可插入位置").append(totalInsertPositions).append("个)\n");
        } else {
            result.append("❌ 不合理 (每页").append(commentsPerPage).append("个 > 总可插入位置").append(totalInsertPositions).append("个)\n");
        }
        
        // 计算需要的页数
        int totalComments = 23532; // 假设总注释数
        int neededPages = (int) Math.ceil((double) totalComments / commentsPerPage);
        result.append("- 基于总注释数").append(totalComments).append("个，需要页数: ").append(neededPages).append(" 页\n");
        
        result.append("\n");
    }
}
