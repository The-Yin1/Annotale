package com.dhy.annotale.test;

import com.dhy.annotale.manager.NovelPaginationManager;
import com.dhy.annotale.NovelService;

import java.util.List;

public class NovelPaginationTest {
    
    public static void main(String[] args) {
        // 测试分页功能
        testPagination();
    }
    
    public static void testPagination() {
        NovelService novelService = new NovelService();
        
        // 模拟小说段落
        List<String> paragraphs = List.of(
                "这是第一个段落，讲述了一个程序员的故事。主角小明是一名刚毕业的大学生，怀揣着对编程的热爱，踏入了这个充满挑战的IT世界。",
                "这是第二个段落，描述了主角的成长历程。小明从小就喜欢计算机，高中时就开始自学编程。虽然家里人都不理解他为什么整天对着电脑敲敲打打，但他知道，这就是他的梦想。",
                "这是第三个段落，展示了编程的魅力。随着工作的深入，小明逐渐发现，编程不仅仅是写代码那么简单。每一行代码背后，都蕴含着深刻的逻辑和思想。",
                "这是第四个段落，讲述了团队合作的重要性。老张告诉小明：好的代码就像好的文章一样，要有清晰的结构，优雅的表达，还要考虑读者的感受。",
                "这是第五个段落，描述了技术创新的过程。小明开始理解这句话的含义。他开始注重代码的可读性，写注释，重构复杂的逻辑，让代码变得更加优雅。",
                "这是第六个段落，讲述了成长的烦恼。随着经验的积累，小明开始承担更多的责任。他开始参与项目的架构设计，带领新人，处理各种技术难题。",
                "这是第七个段落，描述了新的开始。一年后，小明已经从一个新手成长为了一名经验丰富的程序员。他开始思考自己的职业规划，想要尝试更多的技术领域。",
                "这是第八个段落，讲述了学习的重要性。他决定学习新的编程语言，研究新的技术框架，甚至开始写技术博客，分享自己的经验和心得。",
                "这是第九个段落，描述了未来的展望。小明知道，在IT这个行业，学习永远不会停止。每一天都是新的开始，每一次的挑战都是新的机遇。",
                "这是第十个段落，总结了整个故事。这就是一个程序员的故事，关于梦想，关于成长，关于永不停止的学习。"
        );
        
        // 测试分页管理器
        NovelPaginationManager paginationManager = novelService.createPaginationManager(paragraphs, 50, 3);
        
        System.out.println("=== 分页测试 ===");
        System.out.println("总注释数: " + paginationManager.getTotalComments());
        System.out.println("总页数: " + paginationManager.getTotalPages());
        System.out.println("每页注释数: " + paginationManager.getCommentsPerPage());
        System.out.println();
        
        // 测试每一页
        for (int page = 1; page <= paginationManager.getTotalPages(); page++) {
            NovelPaginationManager.PageInfo pageInfo = paginationManager.getPageInfo(page);
            List<String> pageComments = paginationManager.getCommentsForPage(page);
            
            System.out.println("=== " + pageInfo.toString() + " ===");
            for (int i = 0; i < pageComments.size(); i++) {
                System.out.println((i + 1) + ". " + pageComments.get(i));
            }
            System.out.println();
        }
        
        // 测试代码分布
        System.out.println("=== 代码分布测试 ===");
        String codeContent = "public class Test {\n" +
                "    public void method1() {\n" +
                "        System.out.println(\"Hello\");\n" +
                "        int a = 1;\n" +
                "        int b = 2;\n" +
                "        int c = a + b;\n" +
                "        System.out.println(c);\n" +
                "    }\n" +
                "    public void method2() {\n" +
                "        String name = \"World\";\n" +
                "        System.out.println(name);\n" +
                "    }\n" +
                "}";
        
        // 测试第2页的分布
        String result = novelService.distributeNovelToCodeWithPagination(
            codeContent, paragraphs, NovelService.CommentType.SINGLE_LINE, 3, 50, 2, 3
        );
        
        System.out.println("第2页分布结果:");
        String[] lines = result.split("\n");
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].trim().startsWith("//")) {
                System.out.println("第" + (i + 1) + "行: " + lines[i]);
            }
        }
    }
} 