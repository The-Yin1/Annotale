package com.dhy.annotale.test;

import com.dhy.annotale.NovelService;

import java.util.List;

public class NovelDistributionTest {
    
    public static void main(String[] args) {
        // 测试分布逻辑
        testDistribution();
    }
    
    public static void testDistribution() {
        NovelService novelService = new NovelService();
        
        // 模拟代码内容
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
        
        // 模拟小说段落
        List<String> paragraphs = List.of(
                "这是第一个段落，讲述了一个程序员的故事。",
                "这是第二个段落，描述了主角的成长历程。",
                "这是第三个段落，展示了编程的魅力。",
                "这是第四个段落，讲述了团队合作的重要性。",
                "这是第五个段落，描述了技术创新的过程。"
        );
        
        // 测试不同的分布比例
        int[] ratios = {1, 3, 5, 10};
        
        for (int ratio : ratios) {
            System.out.println("=== 分布比例: " + ratio + " ===");
            String result = novelService.distributeNovelToCode(
                codeContent, 
                paragraphs, 
                NovelService.CommentType.SINGLE_LINE, 
                ratio, 
                50
            );
            
            String[] lines = result.split("\n");
            int commentCount = 0;
            for (int i = 0; i < lines.length; i++) {
                if (lines[i].trim().startsWith("//")) {
                    commentCount++;
                    System.out.println("第" + (i + 1) + "行: " + lines[i]);
                }
            }
            System.out.println("总注释数: " + commentCount);
            System.out.println();
        }
    }
} 