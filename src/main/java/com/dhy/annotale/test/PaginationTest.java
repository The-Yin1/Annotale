package com.dhy.annotale.test;

import com.dhy.annotale.manager.NovelPaginationManager;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页功能测试类
 * 用于验证分页逻辑是否正确
 */
public class PaginationTest {
    
    public static void main(String[] args) {
        testPagination();
    }
    
    public static void testPagination() {
        // 模拟大量注释数据
        List<String> mockComments = new ArrayList<>();
        for (int i = 1; i <= 23532; i++) {
            mockComments.add("这是第" + i + "个注释片段，用于测试分页功能。");
        }
        
        System.out.println("=== 分页功能测试 ===");
        System.out.println("总注释数: " + mockComments.size());
        
        // 测试不同的每页注释数
        int[] commentsPerPageOptions = {1, 10, 20, 50, 100, 1000};
        
        for (int commentsPerPage : commentsPerPageOptions) {
            NovelPaginationManager paginationManager = new NovelPaginationManager(mockComments, commentsPerPage);
            
            System.out.println("\n--- 每页" + commentsPerPage + "个注释 ---");
            System.out.println("总页数: " + paginationManager.getTotalPages());
            System.out.println("总注释数: " + paginationManager.getTotalComments());
            
            // 测试第一页
            if (paginationManager.getTotalPages() > 0) {
                NovelPaginationManager.PageInfo page1Info = paginationManager.getPageInfo(1);
                System.out.println("第1页信息: " + page1Info.toString());
                
                List<String> page1Comments = paginationManager.getCommentsForPage(1);
                System.out.println("第1页注释数: " + page1Comments.size());
                if (!page1Comments.isEmpty()) {
                    System.out.println("第1页第一个注释: " + page1Comments.get(0));
                }
            }
            
            // 测试最后一页
            if (paginationManager.getTotalPages() > 1) {
                int lastPage = paginationManager.getTotalPages();
                NovelPaginationManager.PageInfo lastPageInfo = paginationManager.getPageInfo(lastPage);
                System.out.println("第" + lastPage + "页信息: " + lastPageInfo.toString());
                
                List<String> lastPageComments = paginationManager.getCommentsForPage(lastPage);
                System.out.println("第" + lastPage + "页注释数: " + lastPageComments.size());
            }
        }
        
        // 测试页面切换
        System.out.println("\n=== 页面切换测试 ===");
        NovelPaginationManager testManager = new NovelPaginationManager(mockComments, 100);
        
        for (int page = 1; page <= Math.min(5, testManager.getTotalPages()); page++) {
            NovelPaginationManager.PageInfo pageInfo = testManager.getPageInfo(page);
            List<String> pageComments = testManager.getCommentsForPage(page);
            System.out.println("第" + page + "页: " + pageInfo.toString() + ", 注释数: " + pageComments.size());
        }
        
        System.out.println("\n=== 测试完成 ===");
    }
} 