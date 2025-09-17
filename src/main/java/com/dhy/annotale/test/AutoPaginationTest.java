package com.dhy.annotale.test;

import com.dhy.annotale.CodeAnalyzer;
import com.dhy.annotale.NovelService;

import java.util.List;

public class AutoPaginationTest {
    
    public static void main(String[] args) {
        // 测试自动分页功能
        testAutoPagination();
    }
    
    public static void testAutoPagination() {
        NovelService novelService = new NovelService();
        
        // 模拟不同长度的代码
        String shortCode = "public class ShortClass {\n" +
                "    public void method() {\n" +
                "        System.out.println(\"Hello\");\n" +
                "    }\n" +
                "}";
        
        String mediumCode = "public class MediumClass {\n" +
                "    private String name;\n" +
                "    private int age;\n" +
                "    \n" +
                "    public MediumClass(String name, int age) {\n" +
                "        this.name = name;\n" +
                "        this.age = age;\n" +
                "    }\n" +
                "    \n" +
                "    public void process() {\n" +
                "        for (int i = 0; i < 10; i++) {\n" +
                "            System.out.println(i);\n" +
                "        }\n" +
                "    }\n" +
                "}";
        
        String longCode = "public class LongClass {\n" +
                "    private List<String> items;\n" +
                "    private Map<String, Object> config;\n" +
                "    private int counter;\n" +
                "    \n" +
                "    public LongClass() {\n" +
                "        this.items = new ArrayList<>();\n" +
                "        this.config = new HashMap<>();\n" +
                "        this.counter = 0;\n" +
                "    }\n" +
                "    \n" +
                "    public void initialize() {\n" +
                "        items.add(\"item1\");\n" +
                "        items.add(\"item2\");\n" +
                "        items.add(\"item3\");\n" +
                "        config.put(\"timeout\", 5000);\n" +
                "        config.put(\"retries\", 3);\n" +
                "    }\n" +
                "    \n" +
                "    public void processItems() {\n" +
                "        for (String item : items) {\n" +
                "            try {\n" +
                "                processItem(item);\n" +
                "                counter++;\n" +
                "            } catch (Exception e) {\n" +
                "                System.err.println(\"Error processing: \" + item);\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "    \n" +
                "    private void processItem(String item) {\n" +
                "        System.out.println(\"Processing: \" + item);\n" +
                "        // 模拟处理逻辑\n" +
                "        Thread.sleep(100);\n" +
                "    }\n" +
                "}";
        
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
        
        // 测试不同分布比例
        int[] ratios = {3, 5, 10};
        
        for (int ratio : ratios) {
            System.out.println("=== 分布比例: " + ratio + " ===");
            
            // 测试短代码
            System.out.println("--- 短代码测试 ---");
            testCodeAnalysis(shortCode, ratio, paragraphs, novelService);
            
            // 测试中等代码
            System.out.println("--- 中等代码测试 ---");
            testCodeAnalysis(mediumCode, ratio, paragraphs, novelService);
            
            // 测试长代码
            System.out.println("--- 长代码测试 ---");
            testCodeAnalysis(longCode, ratio, paragraphs, novelService);
            
            System.out.println();
        }
    }
    
    private static void testCodeAnalysis(String code, int distributionRatio, List<String> paragraphs, NovelService novelService) {
        // 分析代码
        CodeAnalyzer.CodeAnalysisResult analysis = CodeAnalyzer.analyzeCode(code);
        System.out.println("代码分析: " + analysis.toString());
        
        // 自动计算每页注释数
        int autoCommentsPerPage = novelService.calculateCommentsPerPage(code, distributionRatio, paragraphs, 50);
        System.out.println("自动计算每页注释数: " + autoCommentsPerPage);
        
        // 测试分布效果
        String result = novelService.distributeNovelToCodeAutoPagination(
            code, paragraphs, NovelService.CommentType.SINGLE_LINE, distributionRatio, 50, 1
        );
        
        // 统计注释数量
        String[] lines = result.split("\n");
        int commentCount = 0;
        for (String line : lines) {
            if (line.trim().startsWith("//")) {
                commentCount++;
            }
        }
        
        System.out.println("实际插入注释数: " + commentCount);
        System.out.println("代码行数: " + analysis.getValidCodeLines());
        System.out.println("分布比例: 每" + distributionRatio + "行插入一个注释");
    }
} 