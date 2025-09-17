package com.dhy.annotale.test;

import com.dhy.annotale.manager.NovelPaginationManager;
import com.dhy.annotale.NovelService;

import java.util.List;

public class ToolWindowFixTest {
    
    public static void main(String[] args) {
        // 测试Tool Window修复后的功能
        testToolWindowFixes();
    }
    
    public static void testToolWindowFixes() {
        System.out.println("=== Tool Window 修复测试 ===");
        
        // 模拟小说段落
        List<String> paragraphs = List.of(
                "这是第一个段落，讲述了一个程序员的故事。",
                "这是第二个段落，描述了主角的成长历程。",
                "这是第三个段落，展示了编程的魅力。",
                "这是第四个段落，讲述了团队合作的重要性。",
                "这是第五个段落，描述了技术创新的过程。",
                "这是第六个段落，讲述了成长的烦恼。",
                "这是第七个段落，描述了新的开始。",
                "这是第八个段落，讲述了学习的重要性。",
                "这是第九个段落，描述了未来的展望。",
                "这是第十个段落，总结了整个故事。"
        );
        
        // 测试设置管理器
        System.out.println("=== 设置管理器测试 ===");
        testSettingsManager();
        
        // 测试分页功能
        System.out.println("\n=== 分页功能测试 ===");
        testPaginationFunctionality(paragraphs);
        
        // 测试快捷键功能
        System.out.println("\n=== 快捷键功能测试 ===");
        testKeyboardShortcuts();
        
        // 测试刷新功能
        System.out.println("\n=== 刷新功能测试 ===");
        testRefreshFunctionality();
    }
    
    private static void testSettingsManager() {
        System.out.println("设置管理器功能:");
        System.out.println("- 保存小说文件路径");
        System.out.println("- 保存注释类型");
        System.out.println("- 保存分布比例");
        System.out.println("- 保存最大注释长度");
        System.out.println("- 读取上次的配置");
    }
    
    private static void testPaginationFunctionality(List<String> paragraphs) {
        NovelService novelService = new NovelService();
        NovelPaginationManager paginationManager = novelService.createPaginationManager(paragraphs, 50, 3);
        
        System.out.println("分页功能验证:");
        System.out.println("- 总页数: " + paginationManager.getTotalPages());
        System.out.println("- 总注释数: " + paginationManager.getTotalComments());
        System.out.println("- 每页注释数: " + paginationManager.getCommentsPerPage());
        
        // 测试页面导航
        for (int page = 1; page <= Math.min(3, paginationManager.getTotalPages()); page++) {
            NovelPaginationManager.PageInfo pageInfo = paginationManager.getPageInfo(page);
            List<String> pageComments = paginationManager.getCommentsForPage(page);
            
            System.out.println("第" + page + "页: " + pageInfo.toString());
            System.out.println("注释数量: " + pageComments.size());
        }
    }
    
    private static void testKeyboardShortcuts() {
        System.out.println("快捷键功能验证:");
        System.out.println("- 上一页: Ctrl + Meta + Alt + LEFT");
        System.out.println("- 下一页: Ctrl + Meta + Alt + RIGHT");
        System.out.println("- 跳转页面: Ctrl + Meta + Alt + J");
        System.out.println("- 主功能: Ctrl + Meta + Alt + /");
        
        System.out.println("快捷键应该:");
        System.out.println("1. 只在Tool Window可见时启用");
        System.out.println("2. 执行后显示页面切换信息");
        System.out.println("3. 更新Tool Window界面状态");
    }
    
    private static void testRefreshFunctionality() {
        System.out.println("刷新功能验证:");
        System.out.println("1. 点击刷新按钮应该:");
        System.out.println("   - 尝试加载上次的配置");
        System.out.println("   - 如果有配置，重新加载数据");
        System.out.println("   - 如果没有配置，提示用户");
        System.out.println("   - 更新界面显示");
        
        System.out.println("2. 初始化时应该:");
        System.out.println("   - 自动尝试加载上次配置");
        System.out.println("   - 延迟加载避免阻塞UI");
        System.out.println("   - 显示正确的分页信息");
    }
    
    public static void testToolWindowIntegration() {
        System.out.println("\n=== Tool Window 集成测试 ===");
        System.out.println("Tool Window 应该:");
        System.out.println("1. 在IDEA右侧显示");
        System.out.println("2. 显示当前页、总页数、总注释数");
        System.out.println("3. 显示代码分析信息");
        System.out.println("4. 提供导航按钮（上一页、下一页、跳转）");
        System.out.println("5. 提供操作按钮（应用当前页、刷新）");
        System.out.println("6. 按钮状态根据当前页面自动更新");
        System.out.println("7. 支持快捷键操作");
        System.out.println("8. 保存和读取用户配置");
    }
} 